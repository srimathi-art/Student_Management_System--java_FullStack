/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        ink: {
          950: "#0b1120",
          900: "#0f172a",
          800: "#141d33",
          700: "#1b2745",
          600: "#26365c"
        },
        signal: {
          teal: "#2dd4bf",
          amber: "#f59e0b",
          coral: "#fb7185",
          violet: "#818cf8"
        }
      },
      fontFamily: {
        display: ["'Space Grotesk'", "system-ui", "sans-serif"],
        body: ["'Inter'", "system-ui", "sans-serif"],
        mono: ["'JetBrains Mono'", "ui-monospace", "monospace"]
      },
      boxShadow: {
        glow: "0 0 0 1px rgba(45, 212, 191, 0.15), 0 8px 30px -8px rgba(45, 212, 191, 0.25)"
      }
    },
  },
  plugins: [],
}
