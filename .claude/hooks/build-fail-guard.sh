#!/bin/bash
# PostToolUse hook: build/test 실패 시 분석 강제 리마인더
INPUT=$(cat)
TOOL_NAME=$(echo "$INPUT" | jq -r '.tool_name // empty')
EXIT_CODE=$(echo "$INPUT" | jq -r '.tool_output.exit_code // 0')
COMMAND=$(echo "$INPUT" | jq -r '.tool_input.command // empty')

if [[ "$TOOL_NAME" != "Bash" ]] || [[ "$EXIT_CODE" == "0" ]]; then
  exit 0
fi

if echo "$COMMAND" | grep -qE 'gradlew (build|test|ktlint|detekt)|npm run (build|test|lint)|ruff |mypy |pytest'; then
  jq -n '{
    hookSpecificOutput: {
      hookEventName: "PostToolUse",
      additionalContext: "BUILD/TEST FAILED — STOP. Do NOT retry immediately.\n1. Read the FULL error message, find root cause (Caused by:)\n2. Form a hypothesis before changing code\n3. If version/compatibility issue → run /dependency-check\n4. Make ONE change at a time. Revert if ineffective.\n5. Record error pattern + resolution in active context file."
    }
  }'
fi

exit 0
