react前端框架

前端编译工具：vscode
node 版本建议 v14.18.1
npm 版本建议 6.14.15


### 1.技术栈
react 18 + hook + router6 + antd5 + axios

react v18 
react-router v6 (路由)
antd v4 （ui组件库）
axios （http请求）

### 2.项目启动

npm i 安装依赖
npm start 启动项目

npm config set registry https://registry.npmmirror.com/ 如果执行npm i 太慢可以设置淘宝镜像


### 3.项目结构

src
 | - router 页面路由
 | - service 接口请求
 | - view 页面
 | setupProxy.js 代理服务处理跨域

### 4.hook使用
useState 声明状态变量
useEffect 组件渲染时执行 / 依赖值变化时执行

使用案例
`
const [state, setState] = useState(initialState);
state: 声明变量值
setState： 更新变量方法
setState： 设置初始值，默认null

案例：const [num, setNum] = useState(1);
`
`
 useEffect(()=>{
  // 首次渲染时执行
  },[])

  useEffect(()=>{
  // 依赖值data 变化时执行
  },[data]) 
`
### 5.网址

react 简单学习网站：https://react.docschina.org/learn/writing-markup-with-jsx
antd 网站地址：https://ant-design.antgroup.com/docs/react/introduce-cn