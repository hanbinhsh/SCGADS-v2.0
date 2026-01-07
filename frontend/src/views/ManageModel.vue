<template>
  <div class="main-page">
    <MainHeader></MainHeader>
    <el-main class="fullscreen-section">
      <h1 class="page-name">{{ $t('navigateBar.ManageModel') }}</h1>
      <el-divider />
      
      <!-- ================= 列表表格 (保持不变) ================= -->
      <el-table 
        :data="paginatedListData" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
        v-loading="loading"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="modelName" :label="$t('database.models.model_name')" sortable min-width="140"></el-table-column>
        <!-- 显示算法名称而不是模型类型 -->
        <el-table-column label="Algorithm" sortable min-width="140">
          <template #default="{ row }">
             {{ getAlgorithmName(row.algorithmId) }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('database.models.base_model')" sortable min-width="140">
          <template #default="{ row }">
            {{ row.baseModel == 0 ? 'None' : listData.find(m => m.modelId === row.baseModel)?.modelName || 'None' }}
          </template>
        </el-table-column>
        <el-table-column prop="userName" :label="$t('database.models.user_name')" sortable min-width="160"></el-table-column>
        <el-table-column prop="createdTime" :label="$t('database.models.created_time')" sortable min-width="150">
          <template #default="{ row }">
            {{ formatDate(row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column fixed="right" :label="$t('Operations')" width="180px"  v-if="!isMobile">
          <template #default="{ row }">
            <el-button link type="info" size="small" @click="showDetailsDialog(row)">{{ $t('Detail') }}</el-button>
            <el-button link type="primary" size="small" @click="showEditDialog(row)">{{ $t('Edit') }}</el-button>
            <el-button link type="danger" size="small" @click="showDeleteDialog(row)">{{ $t('Delete') }}</el-button>
          </template>
        </el-table-column>
        <!-- 移动端列省略... -->
      </el-table>
      
      <!-- ================= 分页组件 (保持不变) ================= -->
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
        <el-button type="success" @click="fetchListData">
          {{ $t('Refresh') }}
        </el-button>
        <el-button type="primary" @click="addDialogVisible = true">
          {{ $t('ModelManage.AddModel') }}
        </el-button>
        <el-button type="danger" @click="batchDeleteDialogVisible = true" :disabled="selectedDatas.length === 0">
          {{ $t('BatchDelete') }}
        </el-button>
      </div>
    </div>

    <!-- ================= 对话框区域 ================= -->

    <!-- ... 省略 Delete, BatchDelete, Edit Dialog (逻辑类似，此处重点展示Add Dialog) ... -->
    <!-- 注意：Edit Dialog 也需要根据新的字段进行精简，此处仅展示核心修改的 Add Dialog -->

    <!-- 【核心修改】添加模型对话框 -->
    <el-dialog v-model="addDialogVisible" title="Add Model" width="600px" align-center>
      <el-form :model="modelAdding" label-width="160px" label-position="left">
        
        <!-- 1. 模型名称 -->
        <el-form-item :label="$t('database.models.model_name')" required>
          <el-input v-model="modelAdding.modelName" placeholder="Enter model name"></el-input>
        </el-form-item>

        <!-- 2. 算法选择 (下拉框) -->
        <el-form-item label="Algorithm" required>
          <el-select v-model="modelAdding.algorithmId" placeholder="Select Algorithm" style="width: 100%">
            <el-option
              v-for="item in algorithmList"
              :key="item.algorithmId"
              :label="item.algorithmName"
              :value="item.algorithmId"
            />
          </el-select>
        </el-form-item>

        <!-- 3. 预训练开关 -->
        <el-form-item :label="$t('database.models.pretrain_model')">
          <el-switch v-model="modelAdding.pretrainModel"></el-switch>
        </el-form-item>

        <!-- 4. 预训练模型路径 (仅当开关开启时显示) -->
        <el-form-item :label="$t('database.models.pretrain_model_path')" v-if="modelAdding.pretrainModel" required>
          <el-input v-model="modelAdding.pretrainModelPath" placeholder="Path to pretrained model"></el-input>
        </el-form-item>

        <!-- 5. 模型存储路径 -->
        <el-form-item :label="$t('database.models.model_path')" required>
          <el-input v-model="modelAdding.modelPath" placeholder="Path to save/load model weights"></el-input>
        </el-form-item>

        <!-- 6. 标签映射 -->
        <el-form-item :label="$t('database.models.extract_labels')" required>
          <el-input v-model="modelAdding.extractLabels" placeholder="e.g., extract_labels.csv"></el-input>
        </el-form-item>
        
        <!-- 7. 基础模型 (可选) -->
        <el-form-item :label="$t('database.models.base_model')">
           <el-select v-model="modelAdding.baseModel" placeholder="Select Base Model (Optional)" style="width: 100%" clearable>
            <el-option label="None" :value="0" />
            <el-option
              v-for="item in listData"
              :key="item.modelId"
              :label="item.modelName"
              :value="item.modelId"
            />
          </el-select>
        </el-form-item>

      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addDialogVisible = false; modelAddingReset()">{{ $t('Cancel') }}</el-button>
          <el-button type="primary" @click="modelSave()">{{ $t('Save') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ... 详情对话框等 ... -->

  </div>
</template>

<script>
import MainHeader from "../components/MainHeader.vue";
import axios from 'axios';
import { ElMessage } from 'element-plus';

export default {
  name: 'ModelsPage',
  components: {
    MainHeader
  },
  data() {
    return {
      listData: [],
      paginatedListData: [],
      algorithmList: [], // 存储算法列表
      allUsers: [],
      
      // 控制对话框显示
      addDialogVisible: false,
      editDialogVisible: false,
      deleteDialogVisible: false,
      batchDeleteDialogVisible: false,
      detailsDialogVisible: false,
      
      // 分页与排序
      currentPage: 1,
      pageSize: 10,
      sortProp: '',
      sortOrder: '',
      loading: false,
      windowWidth: window.innerWidth,

      selectedDatas: [],
      selectedData: {}, // 用于编辑/详情

      // 【修改】添加模型的数据对象
      modelAdding: {
        modelName: "",
        algorithmId: null,      // 必填
        modelPath: "",          // 必填
        extractLabels: "extract_labels.csv", // 必填
        pretrainModel: false,   // 开关
        pretrainModelPath: "",  // 选填
        baseModel: 0,           // 默认为0
      },
    };
  },
  computed: {
    isMobile() { return this.windowWidth <= 768; },
    paginationLayout() {
      if (this.windowWidth <= 480) return "prev, pager, next";
      return "total, sizes, prev, pager, next, jumper";
    },
  },
  methods: {
    handleResize() { this.windowWidth = window.innerWidth; },
    
    // ----------------- 数据获取 -----------------
    async fetchListData() { 
        this.loading = true; 
        try {
            const res = await axios.get('/api/models/findAllModels'); 
            this.listData = res.data; 
            this.applySorting(); 
        } catch(e) { console.error(e); }
        this.loading = false; 
    },

    // 获取算法列表 (需要后端提供接口，假设为 /api/algorithm/findAll)
    async fetchAlgorithms() {
      try {
        const res = await axios.get('/api/algorithm/findAll'); // 请确保后端有此接口
        if(res.data.code === 200 || Array.isArray(res.data)) {
             // 适配不同的返回结构
             this.algorithmList = res.data.data || res.data; 
        }
      } catch (e) {
        console.error("Failed to fetch algorithms", e);
      }
    },

    getAlgorithmName(id) {
        const algo = this.algorithmList.find(a => a.algorithmId === id);
        return algo ? algo.algorithmName : id;
    },

    // ----------------- 用户查询 -----------------
    async fetchUsers() {
      try {
        const response = await axios.get('/api/findUsers');
        if (response.data.code === 200) {
          this.allUsers = response.data.data;
        }
      } catch (error) { console.error(error); }
    },
    querySearchUsers(queryString, cb) {
      const results = this.allUsers
        .filter(user => user.userName.toLowerCase().includes(queryString.toLowerCase()))
        .map(user => ({ value: user.userName, userId: user.userId }));
      cb(results);
    },
    // 添加模型时的用户选择回调
    handleUserSelectForAdd(item) {
      this.modelAdding.userName = item.value;
      this.modelAdding.creatorId = item.userId; // 获取 creatorId
    },

    // ----------------- 添加模型 (核心逻辑) -----------------
    getCurrentUserId() {
        // 示例：假设登录后将用户信息存为了 'user' 的 JSON 字符串
        const userStr = localStorage.getItem('user'); 
        if (userStr) {
            const user = JSON.parse(userStr);
            return user.userId; // 返回用户ID
        }
        return null;
    },

    modelAddingReset(){
      this.modelAdding = {
        modelName: "",
        algorithmId: null,
        modelPath: "",
        extractLabels: "extract_labels.csv",
        pretrainModel: false,
        pretrainModelPath: "",
        baseModel: 0,
      };
    },

    async modelSave() {
      // 校验
      if(!this.modelAdding.modelName) return ElMessage.error("Model Name is required");
      if(!this.modelAdding.algorithmId) return ElMessage.error("Algorithm is required");
      if(!this.modelAdding.modelPath) return ElMessage.error("Model Path is required");

      if(this.modelAdding.pretrainModel && !this.modelAdding.pretrainModelPath) {
          return ElMessage.error("Pretrain Model Path is required when Pretrain is enabled");
      }

      const currentUserId = this.getCurrentUserId();
      if (!currentUserId) {
          return ElMessage.error("User not logged in or session expired.");
      }

      const data = this.modelAdding;
      
      // 使用 FormData 构造请求参数 (对应 @RequestParam)
      const formData = new FormData();
      formData.append('modelName', data.modelName);
      formData.append('modelPath', data.modelPath);
      // 如果开启预训练，传路径，否则传空字符串或不传(视后端逻辑，这里传空字符串)
      formData.append('pretrainModelPath', data.pretrainModel ? data.pretrainModelPath : "");
      formData.append('algorithmId', data.algorithmId);
      formData.append('extractLabels', data.extractLabels);
      formData.append('baseModel', data.baseModel || 0);
      formData.append('creatorId', currentUserId);

      try {
        const response = await axios.post('api/models/addModel', formData);
        if (response.data.code === 1 || response.data.code === 200) { // 根据Result类定义调整
          ElMessage.success('Model added successfully');
          this.addDialogVisible = false;
          this.fetchListData();
          this.modelAddingReset();
        } else {
          ElMessage.error(response.data.msg || 'Failed to add Model');
        }
      } catch (error) {
        console.error(error);
        ElMessage.error('Network error or server error');
      }
    },

    // ----------------- 其他通用方法 -----------------
    handleSelectionChange(data) { this.selectedDatas = data; },
    handleSortChange({ prop, order }) { this.sortProp = prop; this.sortOrder = order; this.applySorting(); },
    applySorting() {
      if (this.sortProp && this.sortOrder) {
        this.listData.sort((a, b) => {
          const valueA = a[this.sortProp];
          const valueB = b[this.sortProp];
          return this.sortOrder === 'ascending' ? (valueA > valueB ? 1 : -1) : (valueA < valueB ? 1 : -1);
        });
      }
      this.updatePaginatedDataList();
    },
    updatePaginatedDataList() {
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      this.paginatedListData = this.listData.slice(start, end);
    },
    handleSizeChange(val) { this.pageSize = val; this.updatePaginatedDataList(); },
    handleCurrentChange(val) { this.currentPage = val; this.updatePaginatedDataList(); },
    formatDate(dateString) {
      if(!dateString) return '';
      return new Date(dateString).toLocaleString();
    },
    
    // 简单的占位方法，具体实现参考原代码
    showDetailsDialog(row) { this.selectedData = row; this.detailsDialogVisible = true; },
    showEditDialog(row) { /* 需要根据新结构调整编辑逻辑 */ },
    showDeleteDialog(row) { /* ... */ },
  },
  mounted() {
    this.fetchListData();
    this.fetchUsers();
    this.fetchAlgorithms(); // 获取算法列表用于下拉框
    window.addEventListener('resize', this.handleResize);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
  }
};
</script>

<style scoped>
/* 保持原有样式 */
.pagination {
  margin-top: 20px;
  justify-content: center;
}
.footer {
    padding: 20px;
}
.footer-button-row {
    display: flex;
    justify-content: center;
    gap: 20px;
}
</style>