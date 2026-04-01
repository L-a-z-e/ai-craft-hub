#!/bin/bash
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | jq -r '.tool_input.file_path // empty')

# Only handle plan files under .claude/plans/
if [[ "$FILE_PATH" != *"/.claude/plans/"* ]] || [[ "$FILE_PATH" != *.md ]]; then
  exit 0
fi

FILENAME=$(basename "$FILE_PATH" .md)
CLAUDE_DIR=$(echo "$FILE_PATH" | sed 's|/plans/.*$||')
SESSIONS_DIR="$CLAUDE_DIR/sessions"
CONTEXTS_DIR="$CLAUDE_DIR/contexts"

mkdir -p "$SESSIONS_DIR" "$CONTEXTS_DIR"

CREATED=""

# Create session file if missing
SESSION_FILE="$SESSIONS_DIR/${FILENAME}.md"
if [ ! -f "$SESSION_FILE" ]; then
  cat > "$SESSION_FILE" << TMPL
# Session State
Plan: $FILE_PATH

## Completed
(없음)

## Current

## Remaining

TMPL
  CREATED="sessions/${FILENAME}.md"
fi

# Create context file if missing
CONTEXT_FILE="$CONTEXTS_DIR/${FILENAME}.md"
if [ ! -f "$CONTEXT_FILE" ]; then
  cat > "$CONTEXT_FILE" << TMPL
# Context Notes
Plan: $FILE_PATH

## 주요 결정사항

## 기술 선택 근거

## 제약사항

## 관련 자료

## 특이사항

TMPL
  [ -n "$CREATED" ] && CREATED="$CREATED, "
  CREATED="${CREATED}contexts/${FILENAME}.md"
fi

if [ -n "$CREATED" ]; then
  jq -n --arg msg "Auto-created: $CREATED" '{
    hookSpecificOutput: {
      hookEventName: "PostToolUse",
      additionalContext: $msg
    }
  }'
fi

exit 0
