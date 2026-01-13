<template>
  <div class="main-page">
    <MainHeader></MainHeader>
    <el-main class="fullscreen-section">
      <h1 class="page-name">{{ $t('navigateBar.ManageModel') }}</h1>
      <el-divider />
      
      <!-- ================= 列表表格 ================= -->
      <el-table 
        :data="paginatedListData" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
        v-loading="loading"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="modelName" :label="$t('database.models.model_name')" sortable min-width="140"></el-table-column>
        
        <el-table-column :label="$t('Algorithm')" sortable min-width="140">
          <template #default="{ row }">
             {{ getAlgorithmName(row.algorithmId) }}
          </template>
        </el-table-column>
        
        <el-table-column :label="$t('database.models.base_model')" sortable min-width="140">
          <template #default="{ row }">
            {{ getBaseModelName(row.baseModel) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="creatorId" :label="$t('database.models.user_name')" sortable min-width="160">
          <template #default="{ row }">
            {{ getUserName(row.creatorId) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="createdTime" :label="$t('database.models.created_time')" sortable min-width="150">
          <template #default="{ row }">
            {{ formatDate(row.createdTime) }}
          </template>
        </el-table-column>
        
        <el-table-column fixed="right" :label="$t('Operations')" width="180px" v-if="!isMobile">
          <template #default="{ row }">
            <el-button link type="info" size="small" @click="openDialog('detail', row)">{{ $t('Detail') }}</el-button>
            <el-button link type="primary" size="small" @click="openDialog('edit', row)">{{ $t('Edit') }}</el-button>
            <el-button link type="danger" size="small" @click="openDialog('delete', row)">{{ $t('Delete') }}</el-button>
          </template>
        </el-table-column>
        <el-table-column fixed="right" :label="$t('Operations')" width="100px" v-if="isMobile">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showOptDialog(row)">{{ $t('Detail') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- ================= 分页组件 ================= -->
      <el-pagination 
        class="pagination" 
        @size-change="handleSizeChange" 
        @current-change="handleCurrentChange"
        :current-page="currentPage" 
        :page-sizes="[5, 10, 20, 50]" 
        :page-size="pageSize"
        :layout="paginationLayout"
        :total="listData.length"
        :small="isMobile"
        :hide-on-single-page="false">
      </el-pagination>
    </el-main>

    <!-- ================= 底部按钮行 ================= -->
    <div class="footer">
      <div class="footer-button-row">
        <el-button type="success" @click="fetchListData" :loading="loading">{{ $t('Refresh') }}</el-button>
        <el-button type="danger" @click="batchDeleteDialogVisible = true" :disabled="selectedDatas.length === 0">{{ $t('BatchDelete') }}</el-button>
      </div>
    </div>

    <!-- ================= 对话框区域 ================= -->

    <!-- 1. 编辑模型对话框 -->
    <el-dialog v-model="editDialogVisible" :title="$t('Edit') + ' Model'" width="650px" align-center>
      <el-form :model="modelEditing" label-width="160px" label-position="left">
        <el-form-item :label="$t('database.models.model_name')" required>
          <el-input v-model="modelEditing.modelName"></el-input>
        </el-form-item>
        <el-form-item :label="$t('database.algorithm.algorithm_type')" required>
          <el-select v-model="modelEditing.algorithmId" placeholder="Select Algorithm" style="width: 100%">
            <el-option v-for="item in algorithmList" :key="item.algorithmId" :label="item.algorithmName" :value="item.algorithmId" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('database.models.pretrain_model')">
          <el-switch v-model="modelEditing.pretrainModel" disabled></el-switch>
        </el-form-item>
        <el-form-item :label="$t('database.models.pretrain_model_path')" v-if="modelEditing.pretrainModel">
          <el-input v-model="modelEditing.pretrainModelPath"></el-input>
        </el-form-item>
        <el-form-item :label="$t('database.models.model_path')" required>
          <el-input v-model="modelEditing.modelPath"></el-input>
        </el-form-item>
        <el-form-item :label="$t('database.models.extract_labels')" required>
          <el-input v-model="modelEditing.extractLabels"></el-input>
        </el-form-item>
        
        <!-- 参数列表 -->
        <el-form-item :label="$t('ModelManage.Parameters')">
          <div v-if="modelEditing.parsedParameters.length === 0" style="color: #909399;">No parameters available.</div>
          <div v-for="(param, index) in modelEditing.parsedParameters" :key="index" style="margin-bottom: 8px; display: flex; align-items: center; gap: 10px;">
            <el-input v-model="param.key" disabled style="width: 45%;" placeholder="Key"></el-input>
            <span style="font-weight: bold;"></span>
            <el-input v-model="param.value" style="width: 45%;" placeholder="Value"></el-input>
          </div>
        </el-form-item>

        <el-form-item :label="$t('database.models.user_name')">
          <el-input v-model="modelEditing.userName" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editDialogVisible = false">{{ $t('Cancel') }}</el-button>
          <el-button type="primary" @click="modelEditSave" :loading="submitting">{{ $t('Save') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 参数对话框 -->
    <el-dialog v-model="parametersDialogVisible" :title="$t('modelPage.DefaultParameters')" width="500" align-center>
      <el-form label-width="150px" label-position="left" disabled>
        <!-- 参数输入框 -->
        <el-form-item v-for="(param, index) in parameters" :key="index" :label="param.name">
          <el-input v-model="parameters[index].value" :placeholder="param.value.toString()" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="parametersDialogVisible = false;">{{ $t('Confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 模型图对话框 -->
    <el-dialog v-model="figureDialogVisible" :title="$t('ModelManage.Figure')" align-center>
      <el-row justify="center" class="image-container" id="image-row" style="margin-top: 0;">
        <img :src="figure" alt="Model" class="example-image" />
      </el-row>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="figureDialogVisible = false;">{{ $t('Confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 2. 详情对话框 -->
    <el-dialog v-model="detailsDialogVisible" :title="$t('Detail')" width="600px" align-center>
      <el-descriptions :column="1" border>
        <el-descriptions-item :label="$t('database.models.model_name')">{{ selectedData.modelName }}</el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.algorithm_type')">         
          <el-tag :type="getAlgorithmName(selectedData.algorithmId) === 'scLTH' ? 'success' : getAlgorithmName(selectedData.algorithmId) === 'scMoAnno' ? 'warning' : 'info'">
            {{ getAlgorithmName(selectedData.algorithmId) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.pretrain_model')">
          <el-tag :type="selectedData.pretrainModel ? 'success' : 'info'">{{ selectedData.pretrainModel ? 'Yes' : 'No' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.pretrain_model_path')" v-if="selectedData.pretrainModel">
          <span class="path-text">{{ selectedData.pretrainModelPath }}</span>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.model_path')">
          <span class="path-text">{{ selectedData.modelPath }}</span>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.extract_labels')">
          <span class="path-text">{{ selectedData.extractLabels }}</span>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.base_model')">{{ getBaseModelName(selectedData.baseModel) }}</el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.user_name')">{{ selectedData.userName }}</el-descriptions-item>
        <el-descriptions-item :label="$t('database.models.created_time')">{{ formatDate(selectedData.createdTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        
        <div class="dialog-footer">
          <el-button type="primary" @click="showFigureDialog(selectedData)">{{ $t('ModelManage.Figure') }}</el-button>
          <el-button type="success" @click="showParametersDialog(selectedData)">{{ $t('ModelManage.Parameters') }}</el-button>
          <el-button @click="detailsDialogVisible = false">{{ $t('Close') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 3. 删除确认对话框 -->
    <el-dialog v-model="deleteDialogVisible" title="Warning" width="500" align-center>
      <span>Model <strong style="color: #e74c3c;">{{ selectedData.modelName }}</strong> will be deleted</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">Cancel</el-button>
          <el-button type="danger" @click="confirmDelete" :loading="submitting">Confirm</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 4. 批量删除确认对话框 -->
    <el-dialog v-model="batchDeleteDialogVisible" title="Batch Delete Confirmation" width="500" align-center>
      <span>Are you sure you want to delete the {{ selectedDatas.length }} selected models?</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="batchDeleteDialogVisible = false">Cancel</el-button>
          <el-button type="danger" @click="confirmBatchDelete" :loading="submitting">Confirm</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 1. 移动端操作对话框 -->
    <el-dialog v-model="optDialogVisible" title="Model Details" width="90%" align-center :label="$t('Operations')">
      <div class="operation-buttons">
        <el-button link type="info" size="small" @click="openDialog('detail', currentRow)">{{ $t('Detail') }}</el-button>
        <el-button link type="primary" size="small" @click="openDialog('edit', currentRow)">{{ $t('Edit') }}</el-button>
        <el-button link type="danger" size="small" @click="openDialog('delete', currentRow)">{{ $t('Delete') }}</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import MainHeader from "../components/MainHeader.vue";
import axios from 'axios';
import { ElMessage } from 'element-plus';

export default {
  name: 'ModelsPage',
  components: { MainHeader },
  data() {
    return {
      // 列表数据
      listData: [],
      paginatedListData: [],
      algorithmList: [],
      userCache: {}, // 缓存用户ID->Name映射
      
      // 状态控制
      loading: false,
      submitting: false,
      editDialogVisible: false,
      deleteDialogVisible: false,
      batchDeleteDialogVisible: false,
      detailsDialogVisible: false,
      parametersDialogVisible: false,
      figureDialogVisible: false,
      optDialogVisible: false,
      currentRow: {},
      
      // 分页与布局
      currentPage: 1,
      pageSize: 10,
      sortProp: '',
      sortOrder: '',
      windowWidth: window.innerWidth,

      // 选中数据
      selectedDatas: [],
      selectedData: {}, 

      //图片
      figure:"",

      // 参数编辑
      parameters: [],

      // 编辑表单对象
      modelEditing: {
        modelId: null,
        modelName: "",
        algorithmId: null,
        modelPath: "",
        extractLabels: "",
        pretrainModel: false,
        pretrainModelPath: "",
        parameter: "",
        creatorId: null,
        userName: "",
        parsedParameters: [] 
      }
    };
  },
  computed: {
    isMobile() { return this.windowWidth <= 768; },
    paginationLayout() {
      return this.windowWidth <= 480 ? "prev, pager, next" : "total, sizes, prev, pager, next, jumper";
    },
  },
  methods: {
    // ================== 工具函数 (Helpers) ==================
    formatDate(dateString) {
      return dateString ? new Date(dateString).toLocaleString() : '';
    },
    
    // 解析参数字符串 "A:1;B:2" -> [{key:'A', value:'1'}]
    parseParameters(rawParams) {
      const parsed = [];
      if (!rawParams) return parsed;
      const pairs = rawParams.split(',');
      pairs.forEach(pair => {
        if (pair.trim()) {
          const idx = pair.indexOf(':');
          if (idx > -1) {
            parsed.push({
              key: pair.substring(0, idx).trim(),
              value: pair.substring(idx + 1).trim()
            });
          }
        }
      });
      return parsed;
    },

    // 格式化参数数组 [{key:'A', value:'1'}] -> "A:1;B:2"
    stringifyParameters(paramsArray) {
      if (!paramsArray || paramsArray.length === 0) return "";
      return paramsArray.map(item => `${item.key}:${item.value}`).join(',');
    },

    // 辅助获取名称
    getAlgorithmName(id) {
      const algo = this.algorithmList.find(a => a.algorithmId === id);
      return algo ? algo.algorithmName : (id || 'Unknown');
    },
    getBaseModelName(id) {
      if (id === -1) return this.$t('ModelManage.NoBaseModel');
      if (!id || id === 0) return 'None';
      const m = this.listData.find(m => m.modelId === id);
      return m ? m.modelName : 'Unknown';
    },
    paramTrans(data) {
      console.log(data);
      if (!data.parameter) {
        this.parameters = [];
        return;
      }
      this.parameters = data.parameter.split(',').map(p => {
        const [k, v] = p.split(':');
        return { name: k, value: v };
      });
    },
    showParametersDialog(data) {
      this.paramTrans(data)
      this.parametersDialogVisible = true;
    },
    showOptDialog(row) { this.currentRow = row; this.optDialogVisible = true; },
    async showFigureDialog(data) {
      this.figureDialogVisible = true;
      this.figure = ""; // 先清空，避免显示旧图
      
      try {
        // 调用后端接口获取 Base64 图片
        const res = await axios.get(`/api/algorithm/getFigure?algorithmId=${data.algorithmId}`);
        
        if (res.data.code === 200 && res.data.data) {
          // 拼接 Base64 前缀
          this.figure = `data:image/png;base64,${res.data.data}`;
        } else {
          ElMessage.warning(res.data.msg || "暂无模型图或加载失败");
          // 可以设置一张默认的“暂无图片”占位图
          // this.figure = "data:image/png;base64,..." 
        }
      } catch (error) {
        console.error("加载图片出错:", error);
        ElMessage.error("加载图片失败");
      }
    },
    
    // ================== 用户相关 (User Logic) ==================
    
    // 列表显示用户名
    getUserName(userId) {
      if (!userId) return 'N/A';
      return this.userCache[userId] || `Loading... (${userId})`;
    },

    // 根据ID获取单个用户 (带缓存)
    async fetchUserById(userId) {
      if (!userId || this.userCache[userId]) return;
      try {
        const res = await axios.post('/api/findUserByUserId', { userId: String(userId) });
        this.userCache[userId] = (res.data && res.data.userName) ? res.data.userName : `Unknown (${userId})`;
      } catch (e) {
        this.userCache[userId] = `Error (${userId})`;
      }
    },

    // 批量获取列表中的用户名
    async fetchUserNamesForList() {
      const ids = [...new Set(this.listData.map(item => item.creatorId))].filter(id => id && !this.userCache[id]);
      if (ids.length > 0) {
        await Promise.all(ids.map(id => this.fetchUserById(id)));
      }
    },
    
    // 准备数据中的用户名 (用于编辑/详情回显)
    async prepareUserNameForRow(row) {
      if (!row.creatorId) return 'N/A';
      if (this.userCache[row.creatorId]) return this.userCache[row.creatorId];
      
      // 缓存没有，主动请求一次
      await this.fetchUserById(row.creatorId);
      return this.userCache[row.creatorId];
    },

    // ================== 数据获取 (Data Fetching) ==================
    async fetchListData() { 
        this.loading = true; 
        try {
            const [modelRes, algoRes] = await Promise.all([
                axios.get('/api/model/findAllModels'),
                axios.get('/api/algorithm/findAll')
            ]);
            
            this.listData = modelRes.data;
            // 适配算法接口返回
            this.algorithmList = (algoRes.data.code === 200 || Array.isArray(algoRes.data)) 
                                ? (algoRes.data.data || algoRes.data) : [];
            
            this.applySorting(); 
            this.fetchUserNamesForList();
        } catch(e) { console.error(e); }
        this.loading = false; 
    },

    // ================== 操作处理 (Handlers) ==================
    
    // 统一打开对话框入口
    async openDialog(type, row) {
      if (type === 'delete') {
        this.selectedData = row;
        this.deleteDialogVisible = true;
      } else if (type === 'edit' || type === 'detail') {
        // 准备通用数据
        const parsedParams = this.parseParameters(row.parameter || row.parameters);
        const userName = await this.prepareUserNameForRow(row);
        
        const preparedData = {
            ...row,
            pretrainModel: !!row.pretrainModelPath,
            pretrainModelPath: row.pretrainModelPath || "",
            parsedParameters: parsedParams,
            userName: userName
        };

        if (type === 'edit') {
            this.modelEditing = { ...preparedData };
            this.editDialogVisible = true;
        } else {
            this.selectedData = preparedData;
            this.detailsDialogVisible = true;
        }
      }
    },

    // 1. 保存编辑
    async modelEditSave() {
      if(!this.modelEditing.modelName) return ElMessage.error("Model Name is required");
      
      this.submitting = true;
      const paramStr = this.stringifyParameters(this.modelEditing.parsedParameters);
      
      const fd = new FormData();
      fd.append('modelId', this.modelEditing.modelId);
      fd.append('modelName', this.modelEditing.modelName);
      fd.append('modelPath', this.modelEditing.modelPath);
      fd.append('pretrainModelPath', this.modelEditing.pretrainModel ? this.modelEditing.pretrainModelPath : "");
      fd.append('algorithmId', this.modelEditing.algorithmId);
      fd.append('extractLabels', this.modelEditing.extractLabels);
      fd.append('creatorId', this.modelEditing.creatorId);
      fd.append('parameter', paramStr);

      try {
        const res = await axios.post('/api/model/updateModelByModelId', fd);
        this.handleResponse(res, 'Model updated', () => {
            this.editDialogVisible = false;
        });
      } catch (e) { this.handleError(e); }
      this.submitting = false;
    },

    // 2. 确认删除
    async confirmDelete() {
      this.submitting = true;
      try {
        const res = await axios.post('/api/model/deleteModel', null, { params: { modelId: this.selectedData.modelId } });
        this.handleResponse(res, 'Deleted successfully', () => {
            this.deleteDialogVisible = false;
        });
      } catch (e) { this.handleError(e); }
      this.submitting = false;
    },

    // 3. 批量删除
    async confirmBatchDelete() {
      if (this.selectedDatas.length === 0) return;
      this.submitting = true;
      try {
        const promises = this.selectedDatas.map(item => 
            axios.post('/api/model/deleteModel', null, { params: { modelId: item.modelId } })
        );
        await Promise.all(promises);
        ElMessage.success('Batch delete successful');
        this.batchDeleteDialogVisible = false;
        this.selectedDatas = [];
        this.fetchListData();
      } catch (e) { 
        console.error(e);
        ElMessage.warning('Partial success or error occurred.');
        this.fetchListData();
      }
      this.submitting = false;
    },

    // ================== 通用逻辑 (Common) ==================
    handleResponse(res, successMsg, callback) {
        if (res.data.code === 1 || res.data.code === 200) {
            ElMessage.success(successMsg);
            if(callback) callback();
            this.fetchListData();
        } else {
            ElMessage.error(res.data.msg || 'Operation failed');
        }
    },
    handleError(e) { console.error(e); ElMessage.error('Network error'); },
    
    handleSelectionChange(val) { this.selectedDatas = val; },
    handleSortChange({ prop, order }) { this.sortProp = prop; this.sortOrder = order; this.applySorting(); },
    applySorting() {
      if (this.sortProp && this.sortOrder) {
        this.listData.sort((a, b) => {
          const vA = a[this.sortProp];
          const vB = b[this.sortProp];
          return this.sortOrder === 'ascending' ? (vA > vB ? 1 : -1) : (vA < vB ? 1 : -1);
        });
      }
      this.updatePaginatedDataList();
    },
    updatePaginatedDataList() {
      const start = (this.currentPage - 1) * this.pageSize;
      this.paginatedListData = this.listData.slice(start, start + this.pageSize);
    },
    handleSizeChange(val) { this.pageSize = val; this.updatePaginatedDataList(); },
    handleCurrentChange(val) { this.currentPage = val; this.updatePaginatedDataList(); },
    handleResize() { this.windowWidth = window.innerWidth; }
  },
  mounted() {
    this.fetchListData();
    window.addEventListener('resize', this.handleResize);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
  }
};
</script>

<style scoped>
.path-text {
  /* 核心代码：允许在任意字符间断行 */
  word-break: break-all; 
  
  /* 辅助代码：允许正常换行逻辑 */
  white-space: normal; 
  
  /* 可选：为了好看加点背景和内边距 */
  font-family: monospace;
  background-color: #f5f5f5;
  padding: 5px;
  border-radius: 4px;
}
</style>