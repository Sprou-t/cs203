/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/**/*.{js,jsx,ts,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#e8e9f9',
          100: '#d1d4f3',
          200: '#a3a8e7',
          300: '#757ddb',
          400: '#4751cf',
          500: '#10116b',
          600: '#0e0f5c',
          700: '#0b0c4d',
          800: '#08093e',
          900: '#05062f',
        },
        // Custom dark blue variations
        navy: {
          50: '#f0f0ff',
          500: '#10116b',
          600: '#0e0f5c',
          700: '#0b0c4d',
          800: '#08093e',
          900: '#05062f',
        }
      }
    },
  },
  plugins: [],
}
