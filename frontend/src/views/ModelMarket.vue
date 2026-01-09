<template>
  <div class="main-page">
    <MainHeader></MainHeader>
    <!-- Desktop Sidebar -->
    <el-aside class="sidebar animate__animated animate__fadeInLeft" v-if="!isMobile" :width="isCollapsed ? '64px' : '150px'">
      <div class="sidebar-toggle" @click="toggleSidebar">
        <el-icon :class="{ 'rotate-180': isCollapsed }">
          <ArrowLeft />
        </el-icon>
      </div>
      
      <el-menu 
        :default-active="activeModelType" 
        class="model-menu" 
        @select="handleModelTypeSelect"
        mode="vertical"
        :collapse="isCollapsed">
        <el-menu-item index="single">
          <el-icon><Document /></el-icon>
          <span>{{ $t('modelPage.SingleModality') }}</span>
        </el-menu-item>
        <el-menu-item index="multi">
          <el-icon><Files /></el-icon>
          <span>{{ $t('modelPage.MultiModality') }}</span>
        </el-menu-item>
        <el-menu-item index="deno">
          <el-icon><Filter /></el-icon>
          <span>{{ $t('modelPage.Denoising') }}</span>
        </el-menu-item>
        <el-menu-item index="myModels">
          <el-icon><User /></el-icon>
          <span>{{ $t('modelPage.MyModels') }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- Mobile Navigation -->
    <el-header class="mobile-nav animate__animated animate__fadeInDown" v-if="isMobile">
      <el-menu 
        :default-active="activeModelType" 
        class="model-menu" 
        @select="handleModelTypeSelect"
        mode="horizontal">
        <el-menu-item index="single">
          <el-icon><Document /></el-icon>
          <span>{{ $t('modelPage.SingleModality') }}</span>
        </el-menu-item>
        <el-menu-item index="multi">
          <el-icon><Files /></el-icon>
          <span>{{ $t('modelPage.MultiModality') }}</span>
        </el-menu-item>
        <el-menu-item index="deno">
          <el-icon><Filter /></el-icon>
          <span>{{ $t('modelPage.Denoising') }}</span>
        </el-menu-item>
        <el-menu-item index="myModels">
          <el-icon><User /></el-icon>
          <span>{{ $t('modelPage.MyModels') }}</span>
        </el-menu-item>
      </el-menu>
    </el-header>

    <el-main class="fullscreen-section" v-loading="loading">
      <div class="model-container">
        <!-- Page Title -->
        <div class="page-header animate__animated animate__fadeInDown">
          <h2>{{ getPageTitle() }}</h2>
        </div>

        <!-- Models Grid -->
        <el-row :gutter="20" class="models-grid">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6" v-for="model in filteredModels" :key="model.modelId" class="model-col">
            <el-card class="model-card animate__animated animate__fadeIn" :body-style="{ padding: '0px' }">
              <div class="model-image-container" @click="viewModelImage(model)" style="cursor: pointer;">
                <img 
                  :src="getFigureSrc(model.algorithmId)" 
                  class="model-image" 
                  alt="Model Figure" 
                  loading="lazy"
                />
              </div>
              <div class="model-info">
                <h3>{{ model.modelName }}</h3>
                <!-- 显示算法名称和类型 -->
                <p class="model-type">
                  {{ getAlgorithmName(model.algorithmId) }}
                  <el-tag size="small" effect="plain">{{ getAlgorithmTypeLabel(model.algorithmId) }}</el-tag>
                </p>
                <!-- 显示算法的备注，因为模型本身没有备注了 -->
                <p class="model-description">{{ truncateText(getAlgorithmRemark(model.algorithmId), 100) }}</p>
                
                <div class="model-actions">
                  <el-button type="primary" size="small" @click="viewModelDetails(model)">
                    <el-icon><View /></el-icon>
                    {{ $t('modelPage.View') }}
                  </el-button>
                  <el-button 
                    type="warning" 
                    size="small" 
                    @click="editModel(model)" 
                    :disabled="!isUserModel(model)"
                    v-if="activeModelType === 'myModels' || isUserModel(model)">
                    <el-icon><Edit /></el-icon>
                    {{ $t('modelPage.Edit') }}
                  </el-button>
                  <el-button type="success" size="small" @click="viewModelImage(model)" v-if="model.figureByte">
                    <el-icon><View /></el-icon>
                    {{ $t('modelPage.Image') }}
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- Empty State -->
        <div v-if="filteredModels.length === 0" class="empty-state animate__animated animate__fadeIn">
          <el-empty :description="$t('modelPage.NoModelsFound')">
            <el-button type="primary" @click="goToUpload">{{ $t('modelPage.UploadModel') }}</el-button>
          </el-empty>
        </div>

        <!-- Pagination -->
        <el-pagination 
          class="pagination" 
          @size-change="handleSizeChange" 
          @current-change="handleCurrentChange"
          :current-page="currentPage" 
          :page-sizes="[4, 8, 12, 16]" 
          :page-size="pageSize"
          :layout="paginationLayout"
          :total="totalModels"
          :small="isMobile"
          :hide-on-single-page="false">
        </el-pagination>
      </div>

      <!-- Footer -->
      <div class="footer animate__animated animate__fadeInUp">
        <div class="footer-button-row">
          <!-- <el-input
              v-model="searchQuery"
              :placeholder="$t('modelPage.SearchModels')"
              prefix-icon="Search"
              clearable
              @clear="handleSearch"
              @input="handleSearch"
              class="search-input"
            />&nbsp;&nbsp;&nbsp; -->
            <el-button type="primary" @click="goToUpload">
              <el-icon><Upload /></el-icon>
              {{ $t('modelPage.UploadModel') }}
            </el-button>
        </div>
      </div>
    </el-main>
  </div>

  <!-- Image Dialog -->
  <el-dialog v-model="showModelImage" :title="selectedData.modelName" width="600px" align-center>
    <div class="model-details-image" style="text-align: center; min-height: 200px; display: flex; align-items: center; justify-content: center;">
      
      <!-- 如果图片加载失败或不存在 -->
      <div v-if="figureCache[selectedData.algorithmId] === 'error'">
        <el-empty description="No Image Available" />
      </div>
      
      <!-- 正常显示图片 -->
      <img 
        v-else 
        :src="getFigureSrc(selectedData.algorithmId)" 
        alt="Model Figure" 
        style="max-width: 100%; max-height: 500px; border-radius: 4px;" 
      />
      
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="showModelImage = false">{{ $t('Close') }}</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- Model Details Dialog -->
  <el-dialog v-model="showModelDetails" :title="selectedData.modelName" width="600px" align-center>
    <div class="model-details-info" style="width: 100%;">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="Algorithm">
          {{ getAlgorithmName(selectedData.algorithmId) }}
        </el-descriptions-item>
        
        <el-descriptions-item :label="$t('database.models.model_type')">
          <el-tag>{{ getAlgorithmTypeLabel(selectedData.algorithmId) }}</el-tag>
        </el-descriptions-item>

        <el-descriptions-item :label="$t('database.models.pretrain_model_path')" v-if="selectedData.pretrainModelPath">
          <span class="path-text">{{ selectedData.pretrainModelPath }}</span>
        </el-descriptions-item>

        <el-descriptions-item :label="$t('database.models.user_name')">
          {{ getUserName(selectedData.creatorId) }}
        </el-descriptions-item>

        <el-descriptions-item :label="$t('database.models.created_time')">
          {{ formatDate(selectedData.createdTime) }}
        </el-descriptions-item>
        
        <el-descriptions-item :label="$t('database.models.extract_labels')">
          <span class="path-text">{{ selectedData.extractLabels }}</span>
        </el-descriptions-item>

        <el-descriptions-item :label="$t('modelPage.DefaultParameters')">
          <div v-if="!selectedData.parameter" style="color: #909399;">None</div>
          <!-- 解析参数字符串 "A:1;B:2" -->
          <div v-else v-for="(item, index) in parseParameters(selectedData.parameter)" :key="index" style="margin-bottom: 4px;">
            <el-tag size="small" type="info">{{ item.key }}</el-tag> 
            <span style="margin: 0 8px;">:</span> 
            <span style="font-weight: bold;">{{ item.value }}</span>
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="showModelDetails = false">{{ $t('Close') }}</el-button>
        <el-button 
          type="warning" 
          @click="editModel(selectedData)" 
          :disabled="!isUserModel(selectedData)" 
          v-if="isUserModel(selectedData)">
          {{ $t('modelPage.Edit') }}
        </el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 修改对话框 -->
  <el-dialog v-model="showEditDialog" :title="$t('modelPage.EditModel')" width="600px" align-center>
    <el-form :model="modelEditing" label-width="120px" label-position="left">
      <el-form-item :label="$t('database.models.model_name')">
        <el-input v-model="modelEditing.modelName"></el-input>
      </el-form-item>
      
      <el-form-item label="Parameters">
        <div v-if="modelEditing.parsedParameters.length === 0" style="color: #909399;">No parameters.</div>
        <div v-for="(param, index) in modelEditing.parsedParameters" :key="index" style="margin-bottom: 8px; display: flex; align-items: center; gap: 10px;">
          <el-input v-model="param.key" disabled style="width: 40%;" placeholder="Key"></el-input>
          <span>:</span>
          <el-input v-model="param.value" style="width: 50%;" placeholder="Value"></el-input>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="showEditDialog = false">{{ $t('Cancel') }}</el-button>
        <el-button type="danger" @click="showDeleteDialog = true;">{{ $t('Delete') }}</el-button>
        <el-button type="primary" @click="modelEditingSave()">{{ $t('Save') }}</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 删除确认对话框 -->
  <el-dialog v-model="showDeleteDialog" title="Warning" width="500" align-center>
    <span>Model <strong style="color: #e74c3c;">{{ selectedData.modelName }}</strong> will be deleted</span>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="showDeleteDialog = false">Cancel</el-button>
        <el-button type="danger" @click="deleteData(selectedData.modelId)">
          Confirm
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import MainHeader from "../components/MainHeader.vue";
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { UploadFilled, Search, Upload, View, Edit, Document, Files, Filter, User, ArrowLeft } from "@element-plus/icons-vue";

export default {
  name: "ModelManagementPage",
  components: {
    MainHeader,
  },
  data() {
    return {
      loading: false,
      isCollapsed: false,
      
      // Data
      models: [],
      filteredModels: [],
      algorithms: [], // 存储算法信息
      userCache: {}, // 缓存用户信息
      
      activeModelType: 'single',
      searchQuery: '',
      currentPage: 1,
      pageSize: 8,
      totalModels: 0,
      
      // Dialogs
      showModelDetails: false,
      showEditDialog: false,
      showModelImage: false,
      showDeleteDialog: false,
      
      // Editing
      selectedData: {},
      modelEditing: {
        modelId: null,
        modelName: "",
        parsedParameters: []
      },
      
      figureCache: {}, 

      windowWidth: window.innerWidth,
    };
  },
  computed: {
    isMobile() { return this.windowWidth <= 768; },
    paginationLayout() {
      if (this.windowWidth <= 480) return "prev, pager, next";
      if (this.windowWidth <= 768) return "total, prev, pager, next";
      return "total, sizes, prev, pager, next, jumper";
    },
  },
  methods: {
    handleResize() { this.windowWidth = window.innerWidth; },
    toggleSidebar() {
      this.isCollapsed = !this.isCollapsed;
      localStorage.setItem('modelSidebarCollapsed', this.isCollapsed);
    },
    goToUpload() { this.$router.push('/upload'); },

    // ================= 数据获取 =================
    async fetchModels() {
      try {
        this.loading = true;
        // 并行获取模型和算法列表
        const [modelsRes, algosRes] = await Promise.all([
          axios.get('/api/model/findAllModels'),
          axios.get('/api/algorithm/findAll')
        ]);
        
        this.models = modelsRes.data;
        this.algorithms = (algosRes.data.code === 200 || Array.isArray(algosRes.data)) 
                          ? (algosRes.data.data || algosRes.data) : [];
        console.log(this.algorithms);
        // 批量获取用户信息
        await this.fetchUserNamesForList();

        this.fetchAllFigures();
        this.filterModels();
        this.loading = false;
      } catch (error) {
        console.error("Failed to fetch data:", error);
        ElMessage.error('Failed to load models');
        this.loading = false;
      }
    },

    // ================= 辅助函数 =================
    getAlgorithmById(id) {
      return this.algorithms.find(a => a.algorithmId === id) || {};
    },
    getAlgorithmName(id) {
      return this.getAlgorithmById(id).algorithmName || 'Unknown Algorithm';
    },
    getAlgorithmRemark(id) {
      return this.getAlgorithmById(id).remark || '';
    },
    getAlgorithmTypeLabel(id) {
      const type = this.getAlgorithmById(id).algorithmType;
      // 映射类型到显示文本
      const map = {
        'single': this.$t('modelPage.SingleModality'),
        'multi': this.$t('modelPage.MultiModality'),
        'deno': this.$t('modelPage.Denoising')
      };
      return map[type] || type || 'Unknown';
    },
    
    // 解析参数字符串 "A:1;B:2"
    parseParameters(str) {
      if (!str) return [];
      const res = [];
      str.split(';').forEach(pair => {
        if (pair.trim()) {
          const idx = pair.indexOf(':');
          if (idx > -1) {
            res.push({
              key: pair.substring(0, idx).trim(),
              value: pair.substring(idx + 1).trim()
            });
          }
        }
      });
      return res;
    },
    stringifyParameters(arr) {
      return arr.map(p => `${p.key}:${p.value}`).join(';');
    },

    // ================= 筛选逻辑 =================
    handleModelTypeSelect(type) {
      this.activeModelType = type;
      this.currentPage = 1;
      this.filterModels();
    },
    
    filterModels() {
      let result = [...this.models];
      const currentUserId = this.getCurrentUserId();

      // 1. 根据类型筛选
      if (this.activeModelType === 'myModels') {
        if (currentUserId) {
          result = result.filter(model => model.creatorId === currentUserId);
        } else {
          result = [];
        }
      } else {
        // 需要根据 algorithmId 找到算法，再判断算法类型
        result = result.filter(model => {
          const algo = this.getAlgorithmById(model.algorithmId);
          return algo.algorithmType === this.activeModelType;
        });
      }
      
      // 2. 搜索筛选
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase();
        result = result.filter(model => 
          model.modelName?.toLowerCase().includes(query)
          // 也可以搜索算法名
          || this.getAlgorithmName(model.algorithmId).toLowerCase().includes(query)
        );
      }
      
      this.totalModels = result.length;
      
      // 3. 分页
      const startIndex = (this.currentPage - 1) * this.pageSize;
      this.filteredModels = result.slice(startIndex, startIndex + this.pageSize);
    },
    
    handleSearch() {
      this.currentPage = 1;
      this.filterModels();
    },

    // ================= 用户相关 =================
    getCurrentUserId() {
      const userStr = sessionStorage.getItem('userData');
      return userStr ? JSON.parse(userStr).userId : null;
    },
    isUserModel(model) {
      const currentUserId = this.getCurrentUserId();
      return currentUserId && model.creatorId === currentUserId;
    },
    async fetchUserById(userId) {
      if (!userId || this.userCache[userId]) return;
      try {
        const res = await axios.post('/api/findUserByUserId', { userId: String(userId) });
        this.userCache[userId] = (res.data && res.data.userName) ? res.data.userName : `Unknown (${userId})`;
      } catch (e) {
        this.userCache[userId] = `Error (${userId})`;
      }
    },
    getUserName(userId) {
      if (!userId) return 'N/A';
      return this.userCache[userId] || `Loading...`;
    },
    async fetchUserNamesForList() {
      const ids = [...new Set(this.models.map(m => m.creatorId))].filter(id => id && !this.userCache[id]);
      if (ids.length > 0) {
        await Promise.all(ids.map(id => this.fetchUserById(id)));
      }
    },

    // ================= 编辑与删除 =================
    editModel(model) {
      this.selectedData = model;
      this.modelEditing = {
        modelId: model.modelId,
        modelName: model.modelName,
        // 其他不需要修改的字段保留原值或不传，看后端需求
        // 这里主要允许修改 Name 和 Parameter
        parsedParameters: this.parseParameters(model.parameter),
        // 保留其他必要字段以便回传
        algorithmId: model.algorithmId,
        modelPath: model.modelPath,
        extractLabels: model.extractLabels,
        pretrainModelPath: model.pretrainModelPath,
        creatorId: model.creatorId
      };
      this.showEditDialog = true;
    },

    async modelEditingSave() {
      const formData = new FormData();
      formData.append('modelId', this.modelEditing.modelId);
      formData.append('modelName', this.modelEditing.modelName);
      
      // 重新拼接参数字符串
      const paramStr = this.stringifyParameters(this.modelEditing.parsedParameters);
      formData.append('parameter', paramStr);

      // 补全后端接口需要的其他必填字段 (使用原值)
      formData.append('algorithmId', this.modelEditing.algorithmId);
      formData.append('modelPath', this.modelEditing.modelPath);
      formData.append('extractLabels', this.modelEditing.extractLabels);
      formData.append('pretrainModelPath', this.modelEditing.pretrainModelPath || "");
      formData.append('creatorId', this.modelEditing.creatorId);

      try {
        const response = await axios.post('/api/model/updateModel', formData);
        if (response.data.code === 1 || response.data.code === 200) {
          ElMessage.success('Model updated successfully');
          this.showEditDialog = false;
          this.fetchModels(); // 刷新
        } else {
          ElMessage.error(response.data.msg || 'Update failed');
        }
      } catch (error) {
        console.error(error);
        ElMessage.error('Network error');
      }
    },

    async deleteData(dataId) {
      try {
        const response = await axios.post('/api/model/deleteModel', null, { params: { modelId: dataId } });
        if (response.data.code === 1 || response.data.code === 200) {
          ElMessage.success('Deleted successfully');
          this.fetchModels();
        } else {
          ElMessage.error(response.data.msg);
        }
      } catch (error) {
        console.error(error);
      }
      this.showDeleteDialog = false;
      this.showEditDialog = false;
    },

    async fetchFigure(algorithmId) {
      if (!algorithmId || this.figureCache[algorithmId]) return;

      try {
        // 使用 params 传递 @RequestParam 参数
        const res = await axios.get('/api/algorithm/getFigure', {
            params: { algorithmId: algorithmId }
        });
        
        // 检查 Result.success()
        if (res.data.code === 1 || res.data.code === 200) {
          // 存入缓存 (后端返回的是纯 Base64 字符串)
          this.figureCache[algorithmId] = res.data.data;
        } else {
          // 图片未找到或其他错误，标记一下避免重复请求
          this.figureCache[algorithmId] = 'error';
        }
      } catch (error) {
        console.error(`Failed to fetch figure for algo ${algorithmId}`, error);
        this.figureCache[algorithmId] = 'error'; 
      }
    },

    // 2. 批量加载 (在 fetchModels 结束后调用)
    fetchAllFigures() {
      const algoIds = [...new Set(this.models.map(m => m.algorithmId))];
      algoIds.forEach(id => this.fetchFigure(id));
    },

    // 3. 获取图片 URL (用于 :src)
    getFigureSrc(algorithmId) {
      const imgData = this.figureCache[algorithmId];
      if (!imgData || imgData === 'error') {
        // 返回一个默认占位图，或者空字符串
        return 'https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png';
      }
      return `data:image/png;base64,${imgData}`;
    },

    // 4. 点击查看大图
    viewModelImage(model) {
      this.selectedData = { ...model };
      
      // 如果还没加载图片，尝试加载一次
      if (!this.figureCache[model.algorithmId]) {
          this.fetchFigure(model.algorithmId);
      }
      
      this.showModelImage = true;
    },

    // ================= 视图操作 =================
    viewModelDetails(model) {
      this.selectedData = { ...model };
      this.showModelDetails = true;
    },
    viewModelImage(model) {
      this.selectedData = { ...model };
      this.showModelImage = true;
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.filterModels();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.filterModels();
    },
    formatDate(dateString) {
      return dateString ? new Date(dateString).toLocaleDateString() : '';
    },
    getPageTitle() {
      const titles = {
        'single': this.$t('modelPage.SingleModalityModels'),
        'multi': this.$t('modelPage.MultiModalityModels'),
        'deno': this.$t('modelPage.DenoisingModels'),
        'myModels': this.$t('modelPage.MyModels')
      };
      return titles[this.activeModelType] || this.$t('modelPage.Models');
    },
    truncateText(text, len) {
      if (!text) return '';
      return text.length > len ? text.substring(0, len) + '...' : text;
    }
  },
  mounted() {
    this.fetchModels();
    const savedState = localStorage.getItem('modelSidebarCollapsed');
    if (savedState !== null) this.isCollapsed = savedState === 'true';
    window.addEventListener('resize', this.handleResize);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
  }
};
</script>

<style scoped>
.model-container { flex-grow: 1; display: flex; flex-direction: column; margin-left: 150px; padding-bottom: 20px; }
.sidebar { position: fixed; left: 0; top: 60px; bottom: 0; background-color: #fff; border-right: 1px solid #e6e6e6; z-index: 10; transition: width 0.3s; }
.sidebar-toggle { height: 40px; display: flex; align-items: center; justify-content: center; cursor: pointer; border-bottom: 1px solid #f0f0f0; color: #909399; }
.sidebar-toggle:hover { background-color: #f5f7fa; color: #409EFF; }
.rotate-180 { transform: rotate(180deg); transition: transform 0.3s; }

.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.model-card { height: 100%; transition: all 0.3s; border-radius: 8px; overflow: hidden; }
.model-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
.model-image-container { height: 160px; background-color: #f5f7fa; display: flex; align-items: center; justify-content: center; overflow: hidden; }
.model-image { width: 100%; height: 100%; object-fit: cover; }
.no-image { color: #909399; font-size: 14px; }
.model-info { padding: 16px; }
.model-info h3 { margin: 0 0 8px; font-size: 18px; font-weight: 600; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.model-type { color: #409EFF; font-size: 14px; margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center; }
.model-description { color: #606266; font-size: 14px; margin-bottom: 16px; height: 40px; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.model-actions { display: flex; justify-content: space-between; gap: 5px; }

.path-text { font-family: monospace; background-color: #f5f7fa; padding: 2px 6px; border-radius: 4px; word-break: break-all; }
.pagination { margin-top: 20px; justify-content: center; }
.footer-button-row { display: flex; justify-content: flex-end; gap: 20px; }

@media (max-width: 768px) {
  .model-container { margin-left: 0; }
  .sidebar { display: none; }
}
</style>