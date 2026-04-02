/**
 * CodeMirror 커스텀 테마
 *
 * globals.css 디자인 토큰 기반 dark theme
 */

import { EditorView } from '@codemirror/view'
import { HighlightStyle, syntaxHighlighting } from '@codemirror/language'
import { tags } from '@lezer/highlight'

/** 에디터 기본 테마 */
export const craftHubTheme = EditorView.theme(
  {
    '&': {
      backgroundColor: '#060e20', // surface-container-lowest
      color: '#dae2fd', // on-surface
      fontSize: '14px',
      fontFamily: 'var(--font-mono), monospace',
    },
    '.cm-content': {
      caretColor: '#adc6ff', // primary
      padding: '8px 0',
    },
    '.cm-cursor, .cm-dropCursor': {
      borderLeftColor: '#adc6ff', // primary
    },
    '&.cm-focused .cm-selectionBackground, .cm-selectionBackground, .cm-content ::selection': {
      backgroundColor: '#4d8eff33', // primary-container 20%
    },
    '.cm-panels': {
      backgroundColor: '#131b2e', // surface-container-low
      color: '#dae2fd',
    },
    '.cm-panels.cm-panels-top': {
      borderBottom: '1px solid #424754', // outline-variant
    },
    '.cm-panels.cm-panels-bottom': {
      borderTop: '1px solid #424754',
    },
    '.cm-searchMatch': {
      backgroundColor: '#4d8eff44',
      outline: '1px solid #4d8eff66',
    },
    '.cm-searchMatch.cm-searchMatch-selected': {
      backgroundColor: '#4d8eff66',
    },
    '.cm-activeLine': {
      backgroundColor: '#171f3380', // surface-container 50%
    },
    '.cm-selectionMatch': {
      backgroundColor: '#4d8eff22',
    },
    '&.cm-focused .cm-matchingBracket, &.cm-focused .cm-nonmatchingBracket': {
      backgroundColor: '#4d8eff33',
      outline: '1px solid #4d8eff66',
    },
    '.cm-gutters': {
      backgroundColor: '#0b1326', // surface
      color: '#8c909f', // outline
      border: 'none',
      borderRight: '1px solid #424754',
    },
    '.cm-activeLineGutter': {
      backgroundColor: '#171f33', // surface-container
      color: '#adc6ff', // primary
    },
    '.cm-foldPlaceholder': {
      backgroundColor: '#222a3d', // surface-container-high
      color: '#c2c6d6', // on-surface-variant
      border: 'none',
    },
    '.cm-tooltip': {
      backgroundColor: '#222a3d',
      color: '#dae2fd',
      border: '1px solid #424754',
    },
    '.cm-tooltip .cm-tooltip-arrow:before': {
      borderTopColor: '#424754',
      borderBottomColor: '#424754',
    },
    '.cm-tooltip .cm-tooltip-arrow:after': {
      borderTopColor: '#222a3d',
      borderBottomColor: '#222a3d',
    },
    '.cm-tooltip-autocomplete': {
      '& > ul > li[aria-selected]': {
        backgroundColor: '#4d8eff33',
        color: '#dae2fd',
      },
    },
    '.cm-line': {
      padding: '0 8px',
    },
  },
  { dark: true },
)

/** 구문 하이라이팅 */
export const craftHubHighlightStyle = syntaxHighlighting(
  HighlightStyle.define([
    { tag: tags.keyword, color: '#adc6ff' }, // primary
    { tag: [tags.name, tags.deleted, tags.character, tags.macroName], color: '#dae2fd' },
    { tag: [tags.function(tags.variableName), tags.labelName], color: '#4edea3' }, // secondary
    { tag: [tags.color, tags.constant(tags.name), tags.standard(tags.name)], color: '#ffb786' }, // tertiary
    { tag: [tags.definition(tags.name), tags.separator], color: '#c2c6d6' },
    { tag: [tags.typeName, tags.className, tags.number, tags.changed, tags.annotation, tags.modifier, tags.self, tags.namespace], color: '#ffb786' },
    { tag: [tags.operator, tags.operatorKeyword, tags.url, tags.escape, tags.regexp, tags.link, tags.special(tags.string)], color: '#4edea3' },
    { tag: [tags.meta, tags.comment], color: '#8c909f', fontStyle: 'italic' }, // outline
    { tag: tags.strong, fontWeight: 'bold', color: '#adc6ff' },
    { tag: tags.emphasis, fontStyle: 'italic', color: '#4edea3' },
    { tag: tags.strikethrough, textDecoration: 'line-through' },
    { tag: tags.link, color: '#4d8eff', textDecoration: 'underline' }, // primary-container
    { tag: tags.heading, fontWeight: 'bold', color: '#adc6ff' },
    { tag: [tags.atom, tags.bool, tags.special(tags.variableName)], color: '#ffb786' },
    { tag: [tags.processingInstruction, tags.string, tags.inserted], color: '#4edea3' },
    { tag: tags.invalid, color: '#ffb4ab' }, // error
  ]),
)
