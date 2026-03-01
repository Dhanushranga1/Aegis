import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          50: "#f0f4ff",
          100: "#dde7ff",
          500: "#3b72f0",
          600: "#2b5ed4",
          700: "#1e47b8",
        },
        severity: {
          high: "#dc2626",
          medium: "#d97706",
          low: "#16a34a",
        },
      },
    },
  },
  plugins: [],
};

export default config;
