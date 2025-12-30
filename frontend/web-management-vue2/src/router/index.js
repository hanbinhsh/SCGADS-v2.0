import Vue from "vue";
import Router from "vue-router";

// 主页面
const Main = (r) =>
  require.ensure([], () => r(require("../views/main/index.vue")), "Main");
// 测试页面
const Test = (r) =>
  require.ensure([], () => r(require("../views/test/index.vue")), "Test");

Vue.use(Router);

export default new Router({
  routes: [
    {
      path: "/",
      name: "Main",
      component: Main,
      children: [
        {
          path: "test",
          component: Test,
          name: Test,
        },
      ],
    },
  ],
});
