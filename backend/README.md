# Nikki Backend

AWS Lambda / API Gateway / DynamoDB / CDK based backend for Nikki.

## Commands

- `pnpm install`: install dependencies
- `pnpm test`: run unit tests
- `pnpm lint`: run ESLint
- `pnpm format`: run Prettier
- `pnpm build`: type-check TypeScript
- `pnpm synth`: synthesize the CDK app
- `pnpm cdk bootstrap`: prepare CDK bootstrap resources in the AWS account
- `pnpm cdk deploy`: deploy the backend stack to AWS

## Deployment

See `../docs/deployment.md` for the AWS resources, first deploy steps, health check, Android URL configuration, and cleanup notes.

## Environment

Local secrets are kept in `.env`. Commit only `.env.example`.

AWS secrets such as AI provider API keys should be stored in SSM Parameter Store or Secrets Manager when deployed.
