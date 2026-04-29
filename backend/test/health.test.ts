import { describe, expect, it } from "vitest";
import { createHealthResponse } from "../src/handlers/health.js";

describe("health handler", () => {
  it("returns ok", async () => {
    const response = createHealthResponse();

    expect(response.statusCode).toBe(200);
    expect(response.body).toBe(JSON.stringify({ status: "ok" }));
  });
});
