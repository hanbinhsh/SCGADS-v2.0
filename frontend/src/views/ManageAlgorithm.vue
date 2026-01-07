<template>
  <div class="main-page">
    <MainHeader></MainHeader>
    <el-main class="fullscreen-section">
      <h1 class="page-name">{{ $t('navigateBar.ManageAlgorithm') }}</h1>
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
        <!-- 对应 algorithm_name -->
        <el-table-column prop="algorithmName" :label="$t('database.algorithm.algorithm_name')" sortable min-width="140"></el-table-column>
        <!-- 对应 algorithm_type -->
        <el-table-column prop="algorithmType" :label="$t('database.algorithm.algorithm_type')" sortable width="130">
          <template #default="{ row }">
            <el-tag>{{ row.algorithmType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userName" :label="$t('database.algorithm.user_name')" sortable min-width="140"></el-table-column>
        <el-table-column prop="companyName" :label="$t('database.algorithm.company_name')" sortable min-width="160"></el-table-column>
        <el-table-column prop="createdTime" :label="$t('database.algorithm.created_time')" sortable min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" :label="$t('database.algorithm.remark')" sortable min-width="120" show-overflow-tooltip></el-table-column>
        
        <el-table-column fixed="right" :label="$t('Operations')" width="180px" v-if="!isMobile">
          <template #default="{ row }">
            <el-button link type="info" size="small" @click="showDetailsDialog(row)">{{ $t('Detail') }}</el-button>
            <el-button link type="primary" size="small" @click="showEditDialog(row)">{{ $t('Edit') }}</el-button>
            <el-button link type="danger" size="small" @click="showDeleteDialog(row)">{{ $t('Delete') }}</el-button>el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页组件 -->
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

    <!-- 底部按钮 -->
    <div class="footer">
      <div class="footer-button-row">
        <el-button type="success" @click="fetchListData">{{ $t('Refresh') }}</el-button>
        <el-button type="primary" @click="addDialogVisible = true">{{ $t('AlgorithmManage.AddAlgorithm') }}</el-button>
        <el-button type="danger" @click="batchDeleteDialogVisible = true" :disabled="selectedDatas.length === 0">{{ $t('BatchDelete') }}</el-button>
      </div>
    </div>

    <!-- ================= 添加算法对话框 (集成上传) ================= -->
    <el-dialog v-model="addDialogVisible" :title="$t('AlgorithmManage.AddAlgorithm')" width="850px" align-center>
      <div class="card-alart">
        Note: The uploaded zip file will be decompressed to 'algorithm/{type}/{name}' folder on backend.
      </div>
      <el-form :model="algorithmAdding" label-width="150px" label-position="left">
        <div style="display: flex; gap: 20px;">
          <!-- 左侧：基础信息 -->
          <div style="flex: 1;">
            <el-form-item :label="$t('database.algorithm.algorithm_name')">
              <el-input v-model="algorithmAdding.algorithmName" placeholder="Required (Folder Name)"></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.algorithm_type')">
              <el-select v-model="algorithmAdding.algorithmType" style="width: 100%">
                <el-option label="Single-omic Annotation" value="single" />
                <el-option label="Multi-omics Annotation" value="multi" />
                <el-option label="Denoising" value="deno" />
              </el-select>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.pretrain_model')">
              <el-switch v-model="algorithmAdding.pretrainModel" />
            </el-form-item>
            <!-- 对应 predict_file_path -->
            <el-form-item :label="$t('database.algorithm.predict_file_path')">
              <el-input v-model="algorithmAdding.predictFilePath" placeholder="e.g. predict.py"></el-input>
            </el-form-item>
            <!-- 对应 train_file_path -->
            <el-form-item :label="$t('database.algorithm.train_file_path')">
              <el-input v-model="algorithmAdding.trainFilePath" placeholder="e.g. train.py"></el-input>
            </el-form-item>
            <!-- 对应 figure_path -->
            <el-form-item :label="$t('database.algorithm.figure_path')">
              <el-input v-model="algorithmAdding.figurePath" placeholder="e.g. structure.png"></el-input>
            </el-form-item>
            
            <el-form-item :label="$t('database.algorithm.user_name')">
              <el-autocomplete
                v-model="algorithmAdding.userName"
                :fetch-suggestions="querySearchUsers"
                placeholder="Select User"
                @select="handleUserSelect"
                clearable
              ></el-autocomplete>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.company_name')">
              <el-input v-model="algorithmAdding.companyName" disabled></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.remark')">
              <el-input v-model="algorithmAdding.remark" type="textarea"></el-input>
            </el-form-item>
          </div>

          <!-- 右侧：上传 + 参数 -->
          <div style="flex: 1; border-left: 1px solid #ddd; padding-left: 20px;">
            
            <!-- 上传组件 -->
            <div style="margin-bottom: 20px; border-bottom: 1px dashed #ddd; padding-bottom: 20px;">
              <div style="font-weight: bold; margin-bottom: 10px;">Upload Algorithm Package (.zip)</div>
              <el-upload
                ref="uploadRef"
                action="#"
                :auto-upload="false"
                :limit="1"
                :on-change="handleFileChange"
                :on-remove="handleFileRemove"
                accept=".zip,.tar,.gz"
                drag
              >
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">Drop file here or <em>click to upload</em></div>
              </el-upload>
            </div>

            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold;">{{ $t('database.algorithm.default_parameters') }}</span>
              <el-button type="primary" icon="plus" size="small" @click="addParameter">Add</el-button>
            </div>
            <div style="max-height: 350px; overflow-y: auto; margin-top: 10px;">
              <el-form-item v-for="(param, index) in algorithmAdding.parameters" :key="index" label-width="0px">
                <div style="display: flex; align-items: center; width: 100%;">
                  <span style="width: 30px; font-weight: bold;">{{ index + 1 }}</span>
                  <el-input v-model="param.name" placeholder="Key" style="width: 45%;"></el-input>
                  <el-input v-model="param.value" placeholder="Value" style="width: 45%; margin-left: 10px;"></el-input>
                  <el-button type="danger" icon="delete" circle size="small" @click="removeParameter(index)" style="margin-left: 10px;"></el-button>
                </div>
              </el-form-item>
            </div>
          </div>
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addDialogVisible = false; algorithmAddingReset()">Cancel</el-button>
          <el-button type="warning" @click="algorithmAddingReset()">Reset</el-button>
          <el-button type="primary" @click="saveAlgorithm()">Save</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ================= 编辑对话框 ================= -->
    <el-dialog v-model="editDialogVisible" title="Edit Algorithm" width="850px" align-center>
      <el-form :model="selectedData" label-width="150px" label-position="left">
        <div style="display: flex; gap: 20px;">
          <div style="flex: 1;">
            <el-form-item label="Algorithm Name">
              <el-input v-model="selectedData.algorithmName"></el-input>
            </el-form-item>
            <el-form-item label="Algorithm Type">
              <el-select v-model="selectedData.algorithmType">
                <el-option label="Single-omic Annotation" value="single" />
                <el-option label="Multi-omics Annotation" value="multi" />
                <el-option label="Denoising" value="deno" />
              </el-select>
            </el-form-item>
            <el-form-item label="Pretrain Supported">
              <el-switch v-model="selectedData.pretrainModel" />
            </el-form-item>
            <el-form-item label="Predict Script">
              <el-input v-model="selectedData.predictFilePath"></el-input>
            </el-form-item>
            <el-form-item label="Train Script">
              <el-input v-model="selectedData.trainFilePath"></el-input>
            </el-form-item>
            <el-form-item label="Figure Image">
              <el-input v-model="selectedData.figurePath"></el-input>
            </el-form-item>
            <el-form-item label="User Name">
              <el-autocomplete
                v-model="selectedData.userName"
                :fetch-suggestions="querySearchUsers"
                placeholder="Select User"
                @select="handleUserSelect"
                clearable
              ></el-autocomplete>
            </el-form-item>
            <el-form-item label="Company">
              <el-input v-model="selectedData.companyName" disabled></el-input>
            </el-form-item>
            <el-form-item label="Remark">
              <el-input v-model="selectedData.remark"></el-input>
            </el-form-item>
          </div>
          <!-- 编辑参数 -->
          <div style="flex: 1; border-left: 1px solid #ddd; padding-left: 20px;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold;">Parameters</span>
              <el-button type="primary" icon="plus" size="small" @click="addEditingParameter">Add</el-button>
            </div>
            <div style="max-height: 550px; overflow-y: auto; margin-top: 10px;">
              <el-form-item v-for="(param, index) in parameters" :key="index" label-width="0px">
                <div style="display: flex; align-items: center; width: 100%;">
                  <span style="width: 30px; font-weight: bold;">{{ index + 1 }}</span>
                  <el-input v-model="param.name" style="width: 45%;"></el-input>
                  <el-input v-model="param.value" style="width: 45%; margin-left: 10px;"></el-input>
                  <el-button type="danger" icon="delete" circle size="small" @click="removeEditingParameter(index)" style="margin-left: 10px;"></el-button>
                </div>
              </el-form-item>
            </div>
          </div>
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editDialogVisible = false">Cancel</el-button>
          <el-button type="primary" @click="updateAlgorithm()">Save</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情、参数、图片、删除确认等对话框 (通用) -->
    <!-- ... 省略重复的 Dialog 结构，主要字段改为 algorithm ... -->
    <el-dialog v-model="deleteDialogVisible" title="Warning" width="500" align-center>
      <span>Algorithm <strong style="color: #e74c3c;">{{ selectedData.algorithmName }}</strong> will be deleted</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">Cancel</el-button>
          <el-button type="danger" @click="deleteData(selectedData.algorithmId)">Confirm</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="detailsDialogVisible" title="Algorithm Details" width="600px" align-center>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="Name">{{ selectedData.algorithmName }}</el-descriptions-item>
        <el-descriptions-item label="Type">{{ selectedData.algorithmType }}</el-descriptions-item>
        <el-descriptions-item label="Pretrain">{{ selectedData.pretrainModel ? 'Yes' : 'No' }}</el-descriptions-item>
        <el-descriptions-item label="Train Path">{{ selectedData.trainFilePath }}</el-descriptions-item>
        <el-descriptions-item label="Predict Path">{{ selectedData.predictFilePath }}</el-descriptions-item>
        <el-descriptions-item label="Created">{{ formatDate(selectedData.createdTime) }}</el-descriptions-item>
        <el-descriptions-item label="User">{{ selectedData.userName }}</el-descriptions-item>
        <el-descriptions-item label="Remark">{{ selectedData.remark }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailsDialogVisible = false">Close</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script>
import MainHeader from "../components/MainHeader.vue";
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { UploadFilled } from '@element-plus/icons-vue';

export default {
  name: 'AlgorithmPage',
  components: { MainHeader, UploadFilled },
  data() {
    return {
      listData: [],
      paginatedListData: [],
      loading: false,
      windowWidth: window.innerWidth,
      
      // 分页
      currentPage: 1,
      pageSize: 10,
      
      // 弹窗控制
      addDialogVisible: false,
      editDialogVisible: false,
      deleteDialogVisible: false,
      detailsDialogVisible: false,
      batchDeleteDialogVisible: false,
      
      // 数据选择
      selectedDatas: [],
      selectedData: {},
      
      // 参数编辑
      parameters: [],
      
      // 用户列表
      allUsers: [],

      // 添加表单模型 (对应 Algorithm 实体)
      algorithmAdding: {
        algorithmName: "",
        algorithmType: "single",
        predictFilePath: "predict.py",
        trainFilePath: "train.py",
        figurePath: "structure.png",
        defaultParameters: "", // 后端存字符串
        remark: "",
        userName: "",
        companyName: "",
        pretrainModel: false,
        
        // 辅助字段
        parameters: [], // 前端数组格式
        file: null      // 上传文件
      },
    };
  },
  computed: {
    isMobile() { return this.windowWidth <= 768; },
    paginationLayout() {
      return this.isMobile ? "prev, pager, next" : "total, sizes, prev, pager, next, jumper";
    }
  },
  methods: {
    // ----------------- 数据加载 -----------------
    async fetchListData() {
      this.loading = true;
      try {
        // 假设后端接口为 /api/algorithm/list
        const res = await axios.get('/api/algorithm/findAll'); 
        this.listData = res.data.data || res.data; // 适配不同返回结构
        this.updatePaginatedDataList();
      } catch (e) {
        console.error(e);
        ElMessage.error('Failed to load algorithms');
      }
      this.loading = false;
    },

    // ----------------- 添加算法 (核心逻辑) -----------------
    // 1. 文件监听
    handleFileChange(file) { this.algorithmAdding.file = file.raw; },
    handleFileRemove() { this.algorithmAdding.file = null; },
    
    // 2. 参数操作
    addParameter() { this.algorithmAdding.parameters.push({ name: "", value: "" }); },
    removeParameter(index) { this.algorithmAdding.parameters.splice(index, 1); },

    // 3. 重置
    algorithmAddingReset() {
      this.algorithmAdding = {
        algorithmName: "",
        algorithmType: "single",
        predictFilePath: "predict.py",
        trainFilePath: "train.py",
        figurePath: "structure.png",
        remark: "",
        userName: "",
        companyName: "",
        pretrainModel: false,
        parameters: [],
        file: null
      };
      if (this.$refs.uploadRef) this.$refs.uploadRef.clearFiles();
    },

    // 4. 单独上传文件
    async uploadAlgorithmPackage() {
      if (!this.algorithmAdding.file) return;
      const formData = new FormData();
      formData.append('file', this.algorithmAdding.file);
      formData.append('modelName', this.algorithmAdding.algorithmName); // 复用之前的后端逻辑，参数名可能叫 modelName
      formData.append('modelType', this.algorithmAdding.algorithmType); // 复用之前的后端逻辑，参数名可能叫 modelType
      
      try {
        // 注意：这里可能需要后端新增 /api/algorithm/uploadPackage 接口
        // 或者复用之前的 /api/models/uploadPackage
        await axios.post('/api/algorithm/uploadPackage', formData);
      } catch (e) {
        console.error(e);
        ElMessage.warning('Algorithm info saved, but file upload failed.');
      }
    },

    // 5. 保存
    async saveAlgorithm() {
      if (!this.algorithmAdding.algorithmName) {
        ElMessage.error("Algorithm Name is required");
        return;
      }

      // 转换参数数组为字符串
      const paramStr = this.algorithmAdding.parameters.map(p => `${p.name}:${p.value}`).join(',');
      
      const formData = new FormData();
      formData.append('algorithmName', this.algorithmAdding.algorithmName);
      formData.append('algorithmType', this.algorithmAdding.algorithmType);
      formData.append('predictFilePath', this.algorithmAdding.predictFilePath);
      formData.append('trainFilePath', this.algorithmAdding.trainFilePath);
      formData.append('figurePath', this.algorithmAdding.figurePath);
      formData.append('defaultParameters', paramStr);
      formData.append('remark', this.algorithmAdding.remark);
      formData.append('userName', this.algorithmAdding.userName);
      formData.append('companyName', this.algorithmAdding.companyName);
      formData.append('pretrainModel', this.algorithmAdding.pretrainModel);

      // 第一步：保存元数据
      const res = await axios.post('/api/algorithm/add', formData);
      if (res.data.code === 1 || res.data.code === 200) {
        // 第二步：上传文件
        await this.uploadAlgorithmPackage();
        
        ElMessage.success('Algorithm added successfully');
        this.addDialogVisible = false;
        this.fetchListData();
        this.algorithmAddingReset();
      } else {
        ElMessage.error(res.data.msg || 'Failed to add algorithm');
      }
    },

    // ----------------- 编辑算法 -----------------
    showEditDialog(row) {
      this.selectedData = JSON.parse(JSON.stringify(row));
      this.paramTrans(this.selectedData); // 解析参数字符串到数组
      this.editDialogVisible = true;
    },
    addEditingParameter() { this.parameters.push({ name: "", value: "" }); },
    removeEditingParameter(index) { this.parameters.splice(index, 1); },
    
    async updateAlgorithm() {
      const paramStr = this.parameters.map(p => `${p.name}:${p.value}`).join(',');
      const formData = new FormData();
      formData.append('algorithmId', this.selectedData.algorithmId);
      formData.append('algorithmName', this.selectedData.algorithmName);
      formData.append('algorithmType', this.selectedData.algorithmType);
      formData.append('predictFilePath', this.selectedData.predictFilePath);
      formData.append('trainFilePath', this.selectedData.trainFilePath);
      formData.append('figurePath', this.selectedData.figurePath);
      formData.append('defaultParameters', paramStr);
      formData.append('remark', this.selectedData.remark);
      formData.append('pretrainModel', this.selectedData.pretrainModel);
      
      const res = await axios.post('/api/algorithm/update', formData);
      if(res.data.code === 1 || res.data.code === 200) {
        ElMessage.success('Updated successfully');
        this.editDialogVisible = false;
        this.fetchListData();
      } else {
        ElMessage.error('Update failed');
      }
    },

    // ----------------- 删除逻辑 -----------------
    showDeleteDialog(row) {
      this.selectedData = row;
      this.deleteDialogVisible = true;
    },
    async deleteData(id) {
      const res = await axios.delete(`/api/algorithm/delete?algorithmId=${id}`);
      if(res.data.code === 1 || res.data.code === 200) {
        ElMessage.success('Deleted successfully');
        this.deleteDialogVisible = false;
        this.fetchListData();
      } else {
        ElMessage.error('Delete failed');
      }
    },
    async confirmBatchDelete() {
      for(const item of this.selectedDatas) {
        await axios.delete(`/api/algorithm/delete?algorithmId=${item.algorithmId}`);
      }
      ElMessage.success('Batch delete completed');
      this.batchDeleteDialogVisible = false;
      this.fetchListData();
    },

    // ----------------- 通用辅助 -----------------
    handleSelectionChange(val) { this.selectedDatas = val; },
    handleSortChange({prop, order}) { /* 排序逻辑同上 */ },
    handleSizeChange(val) { this.pageSize = val; this.updatePaginatedDataList(); },
    handleCurrentChange(val) { this.currentPage = val; this.updatePaginatedDataList(); },
    updatePaginatedDataList() {
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      this.paginatedListData = this.listData.slice(start, end);
    },
    showDetailsDialog(row) { this.selectedData = row; this.detailsDialogVisible = true; },
    
    // 参数字符串解析 "k:v,k:v" -> [{name,value}]
    paramTrans(data) {
      if (!data.defaultParameters) {
        this.parameters = [];
        return;
      }
      this.parameters = data.defaultParameters.split(',').map(p => {
        const [k, v] = p.split(':');
        return { name: k, value: v };
      });
    },
    
    // 用户查询 (同 ModelsPage)
    async fetchUsers() {
      const res = await axios.get('/api/findUsers');
      if(res.data.code === 200) this.allUsers = res.data.data;
    },
    querySearchUsers(qs, cb) {
      const res = this.allUsers.filter(u => u.userName.toLowerCase().includes(qs.toLowerCase()))
        .map(u => ({ value: u.userName, userId: u.userId }));
      cb(res);
    },
    async handleUserSelect(item) {
      this.algorithmAdding.userName = item.value;
      this.selectedData.userName = item.value;
      // 获取公司逻辑...
      const res = await axios.get(`/api/findCompanyByUserID?userId=${item.userId}`);
      if(res.data.code === 200) {
        this.algorithmAdding.companyName = res.data.data.companyName;
        this.selectedData.companyName = res.data.data.companyName;
      }
    },
    
    formatDate(str) {
      if(!str) return '';
      return new Date(str).toLocaleString();
    }
  },
  mounted() {
    this.fetchListData();
    this.fetchUsers();
    window.addEventListener('resize', () => { this.windowWidth = window.innerWidth });
  }
};
</script>

<style scoped>
.card-alart {
  background-color: #f0f9eb;
  color: #67c23a;
  padding: 8px 16px;
  border-radius: 4px;
  margin-bottom: 20px;
  font-size: 13px;
}
</style>