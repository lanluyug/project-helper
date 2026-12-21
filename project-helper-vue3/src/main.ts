import { createApp } from 'vue';
import App from './App.vue';
import VueClipboard from 'vue3-clipboard';
import 'element-plus/dist/index.css';
import './assets/css/main.css';

const app = createApp(App);
app.use(VueClipboard, {
    autoSetContainer: true,
    appendToBody: true,
});
app.mount('#app');
