#!/bin/bash
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | jq -r '.tool_input.file_path // empty')

# Only check CLAUDE.md
if [[ "$FILE_PATH" != *"/CLAUDE.md" ]]; then
  exit 0
fi

if [ -f "$FILE_PATH" ]; then
  LINE_COUNT=$(wc -l < "$FILE_PATH" | tr -d ' ')
  if [ "$LINE_COUNT" -gt 100 ]; then
    jq -n --arg count "$LINE_COUNT" '{
      hookSpecificOutput: {
        hookEventName: "PostToolUse",
        additionalContext: ("CLAUDE.md is " + $count + " lines (budget: 100). Move content to .claude/rules/.")
      }
    }'
  fi
fi

exit 0
