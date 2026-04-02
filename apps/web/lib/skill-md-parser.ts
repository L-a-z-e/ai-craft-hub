/**
 * SKILL.md 클라이언트 파서
 *
 * gray-matter는 Node.js fs 의존성이 있어 브라우저에서 동작하지 않으므로
 * 수동 YAML frontmatter 파서를 사용한다.
 */

export interface ParsedMetadata {
  name: string
  description: string
  version: string
  author: string
  license: string
  category: string
  tags: string[]
  modelCompatibility: string[]
}

export interface ParsedComponent {
  type: string // PROMPT, CONTEXT, TOOL, OUTPUT
  content: string
}

export interface ParseError {
  type: 'error' | 'warning'
  field: string
  message: string
}

export interface ParsedSkillMd {
  metadata: ParsedMetadata
  components: ParsedComponent[]
  errors: ParseError[]
}

const VALID_COMPONENT_TYPES = ['PROMPT', 'CONTEXT', 'TOOL', 'OUTPUT']

/** frontmatter(--- 블록)와 body를 분리한다 */
function splitFrontmatter(raw: string): { yaml: string; body: string } {
  const match = raw.match(/^---\s*\n([\s\S]*?)\n---\s*\n([\s\S]*)$/)
  if (!match) {
    return { yaml: '', body: raw }
  }
  return { yaml: match[1], body: match[2] }
}

/** 간단한 YAML key: value 파서 (배열은 `- item` 형태 지원) */
function parseSimpleYaml(yaml: string): Record<string, string | string[]> {
  const result: Record<string, string | string[]> = {}
  const lines = yaml.split('\n')
  let currentKey = ''
  let currentArray: string[] | null = null

  for (const line of lines) {
    // 빈 줄 무시
    if (line.trim() === '') continue

    // 배열 아이템: "  - value"
    const arrayMatch = line.match(/^\s+-\s+(.+)$/)
    if (arrayMatch && currentKey && currentArray !== null) {
      currentArray.push(arrayMatch[1].trim())
      result[currentKey] = currentArray
      continue
    }

    // 이전 배열 종료
    currentArray = null

    // key: value
    const kvMatch = line.match(/^(\w[\w-]*):\s*(.*)$/)
    if (kvMatch) {
      currentKey = kvMatch[1]
      const value = kvMatch[2].trim()

      if (value === '' || value === '[]') {
        // 다음 줄이 배열일 수 있음
        currentArray = []
        result[currentKey] = currentArray
      } else if (value.startsWith('[') && value.endsWith(']')) {
        // 인라인 배열: [a, b, c]
        const items = value
          .slice(1, -1)
          .split(',')
          .map((s) => s.trim().replace(/^["']|["']$/g, ''))
          .filter(Boolean)
        result[currentKey] = items
      } else {
        // 따옴표 제거
        result[currentKey] = value.replace(/^["']|["']$/g, '')
      }
    }
  }

  return result
}

/** body에서 ## 헤딩 기반으로 컴포넌트를 추출한다 */
function parseComponents(body: string): ParsedComponent[] {
  const components: ParsedComponent[] = []
  const sections = body.split(/^## /m).filter(Boolean)

  for (const section of sections) {
    const newlineIndex = section.indexOf('\n')
    if (newlineIndex === -1) continue

    const heading = section.slice(0, newlineIndex).trim().toUpperCase()
    const content = section.slice(newlineIndex + 1).trim()

    if (VALID_COMPONENT_TYPES.includes(heading)) {
      components.push({ type: heading, content })
    }
  }

  return components
}

/** SKILL.md 원문을 파싱한다 */
export function parseSkillMd(raw: string): ParsedSkillMd {
  const normalized = raw.replace(/\r\n/g, '\n')
  const { yaml, body } = splitFrontmatter(normalized)
  const parsed = parseSimpleYaml(yaml)

  const metadata: ParsedMetadata = {
    name: (parsed.name as string) || '',
    description: (parsed.description as string) || '',
    version: (parsed.version as string) || '1.0.0',
    author: (parsed.author as string) || '',
    license: (parsed.license as string) || '',
    category: (parsed.category as string) || '',
    tags: Array.isArray(parsed.tags) ? parsed.tags : [],
    modelCompatibility: Array.isArray(parsed.modelCompatibility)
      ? parsed.modelCompatibility
      : [],
  }

  const components = parseComponents(body)
  const errors = validateSkillMd({ metadata, components, errors: [] })

  return { metadata, components, errors }
}

/** YAML 값에 특수 문자가 포함된 경우 따옴표로 감싸고 이스케이프한다 */
function escapeYamlValue(value: string): string {
  if (/[":{}[\],&*?|>!%#@`]/.test(value) || value.includes('\n')) {
    return `"${value.replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`
  }
  return value
}

/** 메타데이터 + 컴포넌트 → SKILL.md 텍스트를 구성한다 */
export function buildSkillMd(
  metadata: Partial<ParsedMetadata>,
  components: ParsedComponent[],
): string {
  const yamlLines: string[] = []

  if (metadata.name) yamlLines.push(`name: ${escapeYamlValue(metadata.name)}`)
  if (metadata.description) yamlLines.push(`description: ${escapeYamlValue(metadata.description)}`)
  if (metadata.version) yamlLines.push(`version: ${escapeYamlValue(metadata.version)}`)
  if (metadata.author) yamlLines.push(`author: ${escapeYamlValue(metadata.author)}`)
  if (metadata.license) yamlLines.push(`license: ${escapeYamlValue(metadata.license)}`)
  if (metadata.category) yamlLines.push(`category: ${escapeYamlValue(metadata.category)}`)

  if (metadata.tags && metadata.tags.length > 0) {
    yamlLines.push('tags:')
    for (const tag of metadata.tags) {
      yamlLines.push(`  - ${tag}`)
    }
  }

  if (metadata.modelCompatibility && metadata.modelCompatibility.length > 0) {
    yamlLines.push('modelCompatibility:')
    for (const model of metadata.modelCompatibility) {
      yamlLines.push(`  - ${model}`)
    }
  }

  const frontmatter = `---\n${yamlLines.join('\n')}\n---`

  const body = components
    .map((c) => `## ${c.type}\n${c.content}`)
    .join('\n\n')

  return `${frontmatter}\n\n${body}\n`
}

/** SKILL.md 검증 — 필수 필드 확인 */
export function validateSkillMd(parsed: ParsedSkillMd): ParseError[] {
  const errors: ParseError[] = []

  if (!parsed.metadata.name) {
    errors.push({ type: 'error', field: 'name', message: '스킬 이름은 필수입니다' })
  }

  if (!parsed.metadata.description) {
    errors.push({
      type: 'error',
      field: 'description',
      message: '스킬 설명은 필수입니다',
    })
  }

  const hasPrompt = parsed.components.some((c) => c.type === 'PROMPT')
  if (!hasPrompt) {
    errors.push({
      type: 'error',
      field: 'PROMPT',
      message: 'PROMPT 컴포넌트가 최소 1개 필요합니다',
    })
  }

  if (!parsed.metadata.version) {
    errors.push({
      type: 'warning',
      field: 'version',
      message: '버전이 지정되지 않았습니다 (기본값: 1.0.0)',
    })
  }

  return errors
}
