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
        <el-table-column prop="algorithmName" :label="$t('database.algorithm.algorithm_name')" sortable min-width="140"></el-table-column>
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
            <el-button link type="danger" size="small" @click="showDeleteDialog(row)">{{ $t('Delete') }}</el-button>
          </template>
        </el-table-column>
        <el-table-column fixed="right" :label="$t('Operations')" width="100px" v-if="isMobile">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showOptDialog(row)">{{ $t('Detail') }}</el-button>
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

    <!-- 1. 移动端操作对话框 -->
    <el-dialog v-model="optDialogVisible" title="Model Details" width="90%" align-center :label="$t('Operations')">
      <div class="operation-buttons">
        <el-button link type="info" size="small" @click="showDetailsDialog(currentRow)">{{ $t('Detail') }}</el-button>
        <el-button link type="primary" size="small" @click="showEditDialog(currentRow)">{{ $t('Edit') }}</el-button>
        <el-button link type="danger" size="small" @click="showDeleteDialog(currentRow)">{{ $t('Delete') }}</el-button>
      </div>
    </el-dialog>

    <!-- 2. 删除确认对话框 -->
    <el-dialog v-model="deleteDialogVisible" :title="$t('Warning')" width="500" align-center>
      <span>{{ $t('Algorithm') }} <strong style="color: #e74c3c;">{{ selectedData.algorithmName }}</strong> {{ $t('willbedeleted') }}</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">{{ $t('Cancel') }}</el-button>
          <el-button type="danger" @click="deleteData(selectedData.algorithmId)">{{ $t('Confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 3. 批量删除确认对话框 -->
    <el-dialog v-model="batchDeleteDialogVisible" :title="$t('BatchDeleteConfirmation')" width="500" align-center>
      <span>{{ $t('database.algorithm.BatchDelete_note') }}</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="batchDeleteDialogVisible = false">{{ $t('Cancel') }}</el-button>
          <el-button type="danger" @click="confirmBatchDelete">{{ $t('Confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 4. 添加算法对话框 (集成上传) -->
    <el-dialog v-model="addDialogVisible" :title="$t('AlgorithmManage.AddAlgorithm')" width="850px" align-center>
      <div class="card-alart">
        {{ $t('database.algorithm.AddAlgorithmNote') }}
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
            <el-form-item :label="$t('database.algorithm.predict_file_path')">
              <el-input v-model="algorithmAdding.predictFilePath" placeholder="e.g. predict.py"></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.train_file_path')">
              <el-input v-model="algorithmAdding.trainFilePath" placeholder="e.g. train.py"></el-input>
            </el-form-item>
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
            <div style="margin-bottom: 20px; border-bottom: 1px dashed #ddd; padding-bottom: 20px;">
              <div style="font-weight: bold; margin-bottom: 10px;">{{ $t('database.algorithm.Upload_Algorithm_Package') }}</div>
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
              <el-button type="primary" icon="plus" size="small" @click="addParameter">{{ $t('Add') }}</el-button>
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
          <el-button @click="addDialogVisible = false; algorithmAddingReset()">{{ $t('Cancel') }}</el-button>
          <el-button type="warning" @click="algorithmAddingReset()">{{ $t('Reset') }}</el-button>
          <el-button type="primary" @click="saveAlgorithm()">{{ $t('Save') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 5. 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" :title="$t('database.algorithm.Edit_Algorithm')" width="850px" align-center>
      <el-form :model="selectedData" label-width="150px" label-position="left">
        <div style="display: flex; gap: 20px;">
          <div style="flex: 1;">
            <el-form-item :label="$t('database.algorithm.algorithm_name')">
              <el-input v-model="selectedData.algorithmName"></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.algorithm_type')">
              <el-select v-model="selectedData.algorithmType">
                <el-option label="Single-omic Annotation" value="single" />
                <el-option label="Multi-omics Annotation" value="multi" />
                <el-option label="Denoising" value="deno" />
              </el-select>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.pretrain_model')">
              <el-switch v-model="selectedData.pretrainModel" />
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.predict_file_path')">
              <el-input v-model="selectedData.predictFilePath"></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.train_file_path')">
              <el-input v-model="selectedData.trainFilePath"></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.figure_path')">
              <el-input v-model="selectedData.figurePath"></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.user_name')">
              <el-autocomplete
                v-model="selectedData.userName"
                :fetch-suggestions="querySearchUsers"
                placeholder="Select User"
                @select="handleUserSelect"
                clearable
              ></el-autocomplete>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.company_name')">
              <el-input v-model="selectedData.companyName" disabled></el-input>
            </el-form-item>
            <el-form-item :label="$t('database.algorithm.remark')">
              <el-input v-model="selectedData.remark"></el-input>
            </el-form-item>
          </div>
          <!-- 编辑参数 -->
          <div style="flex: 1; border-left: 1px solid #ddd; padding-left: 20px;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold;">{{ $t('database.algorithm.default_parameters') }}</span>
              <el-button type="primary" icon="plus" size="small" @click="addEditingParameter">{{ $t('Add') }}</el-button>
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
          <el-button @click="editDialogVisible = false">{{ $t('Cancel') }}</el-button>
          <el-button type="primary" @click="updateAlgorithm()">{{ $t('Save') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 6. 参数详情对话框 -->
    <el-dialog v-model="parametersDialogVisible" :title="$t('modelPage.DefaultParameters')" width="500" align-center>
      <el-form label-width="150px" label-position="left" disabled>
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

    <!-- 7. 模型图对话框 -->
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

    <!-- 8. 详情对话框 -->
    <el-dialog v-model="detailsDialogVisible" :title="$t('managePage.AlgorithmDetails')" width="600px" align-center>
      <el-descriptions :column="1" border>
        <el-descriptions-item :label="$t('database.algorithm.algorithm_name')">
          <span style="font-weight: bold; color: #409eff;">{{ selectedData.algorithmName }}</span>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.algorithm_type')">
          <el-tag :type="selectedData.algorithmType === 'single' ? 'success' : selectedData.algorithmType === 'multi' ? 'warning' : 'info'">
            {{ selectedData.algorithmType === 'single' ? 'Single-omic Annotation' : 
              selectedData.algorithmType === 'multi' ? 'Multi-omics Annotation' : 'Denoising' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.pretrain_model')">
          <el-tag :type="selectedData.pretrainModel ? 'success' : 'warning'">
            {{ selectedData.pretrainModel ? 'Yes' : 'No' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.predict_file_path')">
          <div class="path-item">{{ selectedData.predictFilePath || 'Not specified' }}</div>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.train_file_path')">
          <div class="path-item">{{ selectedData.trainFilePath || 'Not specified' }}</div>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.figure_path')">
          <div class="path-item">{{ selectedData.figurePath || 'Not specified' }}</div>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.created_time')">
          {{ formatDate(selectedData.createdTime) }}
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.user_name')" v-if="selectedData.userName">
          {{ selectedData.userName }}
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.company_name')" v-if="selectedData.companyName">
          {{ selectedData.companyName }}
        </el-descriptions-item>
        <el-descriptions-item :label="$t('database.algorithm.remark')" v-if="selectedData.remark">
          {{ selectedData.remark }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
            <el-button type="primary" @click="showFigureDialog(selectedData)">{{ $t('ModelManage.Figure') }}</el-button>
            <el-button type="success" @click="showParametersDialog(selectedData)">{{ $t('ModelManage.Parameters') }}</el-button>
          <el-button @click="detailsDialogVisible = false">{{ $t('Close') }}</el-button>
        </div>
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
      parametersDialogVisible: false,
      figureDialogVisible: false,
      
      // 数据选择
      selectedDatas: [],
      selectedData: {},
      currentRow: {},
      optDialogVisible: false,
      
      // 参数编辑
      parameters: [],
      
      // 用户列表
      allUsers: [],
      
      // 图片
      figure: "",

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
        const res = await axios.get('/api/algorithm/findAll'); 
        this.listData = res.data.data || res.data; 
        this.updatePaginatedDataList();
      } catch (e) {
        console.error(e);
        ElMessage.error('Failed to load algorithms');
      }
      this.loading = false;
    },

    // ----------------- 添加算法 (核心逻辑) -----------------
    handleFileChange(file) { this.algorithmAdding.file = file.raw; },
    handleFileRemove() { this.algorithmAdding.file = null; },
    
    addParameter() { this.algorithmAdding.parameters.push({ name: "", value: "" }); },
    removeParameter(index) { this.algorithmAdding.parameters.splice(index, 1); },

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

    async uploadAlgorithmPackage() {
      if (!this.algorithmAdding.file) return;
      const formData = new FormData();
      formData.append('file', this.algorithmAdding.file);
      formData.append('modelName', this.algorithmAdding.algorithmName);
      formData.append('modelType', this.algorithmAdding.algorithmType);
      
      try {
        await axios.post('/api/algorithm/uploadPackage', formData);
      } catch (e) {
        console.error(e);
        ElMessage.warning('Algorithm info saved, but file upload failed.');
      }
    },

    async saveAlgorithm() {
      if (!this.algorithmAdding.algorithmName) {
        ElMessage.error("Algorithm Name is required");
        return;
      }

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
      formData.append('pretrainModel', this.algorithmAdding.pretrainModel ? 1 : 0);

      const res = await axios.post('/api/algorithm/add', formData);
      if (res.data.code === 1 || res.data.code === 200) {
        await this.uploadAlgorithmPackage();
        
        ElMessage.success(this.$t('database.algorithm.AddSuccess'));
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
      this.paramTrans(this.selectedData);

      // 【核心修改】将数字 (1/0) 转换为 布尔值 (true/false)，以便 Switch 正确显示
      this.selectedData.pretrainModel = (this.selectedData.pretrainModel === 1 || this.selectedData.pretrainModel === true);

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
      formData.append('pretrainModel', this.selectedData.pretrainModel ? 1 : 0);
      
      // 补充上传者和公司名
      formData.append('userName', this.selectedData.userName);
      formData.append('companyName', this.selectedData.companyName);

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
      ElMessage.success(this.$t('database.algorithm.BatchDeleteSuccess'));
      this.batchDeleteDialogVisible = false;
      this.fetchListData();
    },

    // ----------------- 通用辅助 -----------------
    showOptDialog(row) { this.currentRow = row; this.optDialogVisible = true; },
    handleSelectionChange(val) { this.selectedDatas = val; },
    handleSortChange({prop, order}) { 
        this.sortProp = prop;
        this.sortOrder = order;
        this.applySorting();
    },
    handleSizeChange(val) { this.pageSize = val; this.updatePaginatedDataList(); },
    handleCurrentChange(val) { this.currentPage = val; this.updatePaginatedDataList(); },
    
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
    showDetailsDialog(row) { this.selectedData = row; this.detailsDialogVisible = true; },
    showParametersDialog(data) { this.paramTrans(data); this.parametersDialogVisible = true; },
    //showFigureDialog(data){ this.figureDialogVisible = true; this.figure = `data:image/png;base64,${data.figureByte}`; }, // Assuming figureByte exists or logic adapted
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
      const res = await axios.get(`/api/findCompanyByUserID?userId=${item.userId}`);
      if(res.data.code === 200) {
        this.algorithmAdding.companyName = res.data.data.companyName;
        this.selectedData.companyName = res.data.data.companyName;
      }
    },
    
    formatDate(str) {
      if(!str) return '';
      return new Date(str).toLocaleString(undefined, { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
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
.path-item {
  word-break: break-all;
  font-family: monospace;
  background-color: #f5f5f5;
  padding: 5px;
  border-radius: 4px;
}
.dark-mode .path-item {
  background-color: #333333;
}
</style>