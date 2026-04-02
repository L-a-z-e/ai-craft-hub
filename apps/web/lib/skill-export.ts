/**
 * SKILL.md 파일 다운로드 유틸리티
 *
 * Blob URL을 생성하여 브라우저에서 마크다운 파일을 다운로드한다.
 */
export function downloadSkillMd(content: string, fileName: string): void {
  const blob = new Blob([content], { type: 'text/markdown;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = fileName.endsWith('.md') ? fileName : `${fileName}.md`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}
