import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import AutoImport from 'unplugin-auto-import/vite';
import Components from 'unplugin-vue-components/vite';
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers';

export default defineConfig({
    plugins: [
        vue(),
        AutoImport({
            resolvers: [ElementPlusResolver()]
        }),
        Components({
            resolvers: [ElementPlusResolver()]
        })
    ],
    resolve: {
        alias: {
            '@': '/src',
        }
    },
    define: {
        __VUE_PROD_HYDRATION_MISMATCH_DETAILS__: "true",
    },
    server: {
        host: '0.0.0.0',
        port: 7999,
        open: true,
        cors: true,
        proxy: {
            '/api': {
                // 远程后端，需要时换回此行并注释掉本机地址
                // target: 'http://192.168.168.11:8737',
                
                target: 'http://localhost:8737',
                changeOrigin: true,
                secure: false,
                rewrite: (path) => path.replace('^/api', '')
            }
        },
    },
});
