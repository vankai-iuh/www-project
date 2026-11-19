import js from '@eslint/js'
import globals from 'globals'
import reactHooks from 'eslint-plugin-react-hooks'
import reactRefresh from 'eslint-plugin-react-refresh'
import importX from 'eslint-plugin-import-x'
import { createTypeScriptImportResolver } from 'eslint-import-resolver-typescript'
import tseslint from 'typescript-eslint'
import { defineConfig, globalIgnores } from 'eslint/config'

const features = ['account', 'supplier', 'contract', 'menu', 'order', 'payment']

export default defineConfig([
  globalIgnores(['dist', 'src/lib/api/schema.d.ts']),
  {
    files: ['**/*.{ts,tsx}'],
    extends: [
      js.configs.recommended,
      tseslint.configs.recommended,
      reactHooks.configs.flat.recommended,
      reactRefresh.configs.vite,
    ],
    languageOptions: {
      globals: globals.browser,
    },
  },
  {
    // Cấu trúc frontend (ADR-007): feature không import lẫn nhau; phụ thuộc một chiều: dùng chung, features, app.
    files: ['src/**/*.{ts,tsx}'],
    plugins: { 'import-x': importX },
    // Phân giải alias @ và đường dẫn TypeScript; thiếu dòng này quy tắc không nhận ra import nào vi phạm.
    settings: { 'import-x/resolver-next': [createTypeScriptImportResolver()] },
    rules: {
      'import-x/no-restricted-paths': ['error', {
        zones: [
          ...features.map((f) => ({ target: `./src/features/${f}`, from: './src/features', except: [`./${f}`] })),
          { target: './src/features', from: './src/app' },
          {
            target: ['./src/components', './src/hooks', './src/lib', './src/types', './src/utils'],
            from: ['./src/features', './src/app'],
          },
        ],
      }],
    },
  },
  {
    // Component của shadcn/ui xuất cả component lẫn biến thể (buttonVariants...), không phải lỗi.
    files: ['src/components/ui/**/*.tsx'],
    rules: { 'react-refresh/only-export-components': 'off' },
  },
])
