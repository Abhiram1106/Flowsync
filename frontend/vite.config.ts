import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
  plugins: [react()],
  build: {
    sourcemap: false,
    rollupOptions: {output: {manualChunks(id) {
      if(id.includes('node_modules/recharts') || id.includes('node_modules/d3-')) return 'charts';
      if(id.includes('node_modules/@mui/') || id.includes('node_modules/@emotion/')) return 'material';
    }}},
  },
  server: {host:'127.0.0.1',port:5173,strictPort:true,cors:false},
});
