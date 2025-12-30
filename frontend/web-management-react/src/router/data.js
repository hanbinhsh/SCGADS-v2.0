import { lazy } from 'react';

const routes = [
  {
    path: '/test',
    component: lazy(() => import('../views/test')),
    meta: { title: '测试页面', menuKey: 'test' },
  },
  {
    path: '/test1',
    component: lazy(() => import('../views/test1')),
    meta: { title: '测试页面1', menuKey: 'test1' },
  },
];

export default routes;
