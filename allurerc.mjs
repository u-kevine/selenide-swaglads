import { defineConfig } from "allure";

export default defineConfig({
  name: "Swag Labs UI Tests",
  output: "./target/allure-report",
  historyPath: "./target/allure-history.jsonl",
  plugins: {
    awesome: {
      options: {
        reportLanguage: "en",
      },
    },
  },
});