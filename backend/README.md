# Nikki Backend

AWS Lambda / API Gateway / DynamoDB / CDK based backend for Nikki.

## Commands

- `pnpm install`: install dependencies
- `pnpm test`: run unit tests
- `pnpm lint`: run ESLint
- `pnpm format`: run Prettier
- `pnpm build`: type-check TypeScript
- `pnpm synth`: synthesize the CDK app

## Environment

Local secrets are kept in `.env`. Commit only `.env.example`.

AWS secrets such as AI provider API keys should be stored in SSM Parameter Store or Secrets Manager when deployed.
