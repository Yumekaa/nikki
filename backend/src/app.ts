import { App } from "aws-cdk-lib";
import { NikkiBackendStack } from "./stacks/nikki-backend-stack.js";

const app = new App();

new NikkiBackendStack(app, "NikkiBackendStack");
