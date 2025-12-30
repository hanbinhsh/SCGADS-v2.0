import Vue from 'vue'
import axios from 'axios';
import Moment from 'moment'
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';

import httpRequest from './service/index';
import router from './router';
import App from './App.vue'


Vue.config.Moment = Moment
Vue.prototype.axios = httpRequest;
Vue.config.productionTip = false

Vue.prototype.$axios =axios;
Moment.locale('zh-cn')
Vue.use(ElementUI);


new Vue({
  router,
  render: h => h(App),
}).$mount('#app')