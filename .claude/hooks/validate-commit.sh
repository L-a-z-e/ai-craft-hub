#!/bin/bash
INPUT=$(cat)
COMMAND=$(echo "$INPUT" | jq -r '.tool_input.command // empty')

# Only check git commit commands
if [[ "$COMMAND" != *"git commit"* ]]; then
  exit 0
fi

# commit message 부분만 추출하여 검사 (명령 전체가 아닌 -m "..." 내용만)
MSG=$(echo "$COMMAND" | sed -n "s/.*-m[[:space:]]*[\"']\(.*\)[\"'].*/\1/p")
if [ -z "$MSG" ]; then
  # heredoc 방식 commit도 체크
  MSG=$(echo "$COMMAND" | sed -n "s/.*-m.*<<<[[:space:]]*[\"']\(.*\)[\"'].*/\1/p")
fi

if echo "$MSG" | grep -qiE 'Co-Authored-By|Claude (AI|Code|Opus|Sonnet|Haiku)|GPT-[0-9]|GitHub Copilot|Gemini (Pro|Ultra)'; then
  echo "Commit message must not contain Co-Authored-By or AI tool names (project rule)" >&2
  exit 2
fi

exit 0
