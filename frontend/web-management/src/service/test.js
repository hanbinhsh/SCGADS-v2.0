// 请求案例
import { get, post } from './index';


/**
 * 获取所有数据
 * @param config
 */
export function getData(config) {
  return get(`/api/v1/topics`,{
    page: config.page,
    limit: config.limit,
    tab: config.tab
  });
}



/**
 * 删除模块页面元素
 * @param config
 */
export function deleteElement(id) {
  return post(`/page/element/delete/${id}`);
}