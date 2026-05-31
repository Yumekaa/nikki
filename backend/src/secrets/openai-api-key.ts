import { GetParameterCommand, SSMClient } from "@aws-sdk/client-ssm";
import { openAiConfig } from "../config/openai.js";

const ssmClient = new SSMClient({});

let cachedOpenAiApiKey: string | undefined;

export const getOpenAiApiKey = async (): Promise<string> => {
  if (cachedOpenAiApiKey != null) {
    return cachedOpenAiApiKey;
  }

  const response = await ssmClient.send(
    new GetParameterCommand({
      Name: openAiConfig.apiKeyParameterName,
      WithDecryption: true
    })
  );
  const apiKey = response.Parameter?.Value;

  if (apiKey == null || apiKey.trim() === "") {
    throw new Error("OpenAI API key parameter is empty.");
  }

  cachedOpenAiApiKey = apiKey;
  return cachedOpenAiApiKey;
};
