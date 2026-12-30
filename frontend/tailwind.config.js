/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        ink: {
          DEFAULT: '#171B2E',
          light: '#2E3355',
          soft: '#454B72',
        },
        paper: {
          DEFAULT: '#EDEBE3',
          raised: '#F7F6F1',
          line: '#D9D6C9',
        },
        seal: {
          DEFAULT: '#B8862B',
          dark: '#8F6A20',
        },
        alert: {
          DEFAULT: '#A6372B',
          soft: '#F1DAD6',
        },
        confirm: {
          DEFAULT: '#3D6B4C',
          soft: '#DCE6DE',
        },
      },
      fontFamily: {
        display: ['"Source Serif 4"', 'Georgia', 'serif'],
        body: ['"IBM Plex Sans"', 'system-ui', 'sans-serif'],
        mono: ['"IBM Plex Mono"', 'monospace'],
      },
      borderRadius: {
        card: '4px',
      },
    },
  },
  plugins: [],
}
