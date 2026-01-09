<template>
  <div class="main-page">
    <MainHeader></MainHeader>
    <!-- 桌面端侧边栏 -->
    <el-aside class="sidebar animate__animated animate__fadeInLeft" v-if="!isMobile" :width="isCollapsed ? '64px' : '150px'">
      <div class="sidebar-toggle" @click="toggleSidebar">
        <el-icon :class="{ 'rotate-180': isCollapsed }">
          <ArrowLeft />
        </el-icon>
      </div>
      
      <el-menu 
        :default-active="activeTask" 
        class="task-menu" 
        @select="handleTaskSelect"
        mode="vertical"
        :collapse="isCollapsed">
        <el-menu-item index="annotation">
          <el-icon><Edit /></el-icon>
          <span>{{ $t('uploadPage.Annotation') }}</span>
        </el-menu-item>
        <el-menu-item index="training">
          <el-icon><Cpu /></el-icon>
          <span>{{ $t('uploadPage.Training') }}</span>
        </el-menu-item>
        <el-menu-item index="denoising">
          <el-icon><Filter /></el-icon>
          <span>{{ $t('uploadPage.Denoising') }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <!-- 移动端侧边栏（顶部水平菜单） -->
    <el-header class="mobile-nav animate__animated animate__fadeInDown" v-if="isMobile">
      <el-menu 
        :default-active="activeTask" 
        class="task-menu" 
        @select="handleTaskSelect"
        mode="horizontal">
        <el-menu-item index="annotation">
          <el-icon><Edit /></el-icon>
          <span>{{ $t('uploadPage.Annotation') }}</span>
        </el-menu-item>
        <el-menu-item index="training">
          <el-icon><Cpu /></el-icon>
          <span>{{ $t('uploadPage.Training') }}</span>
        </el-menu-item>
        <el-menu-item index="denoising">
          <el-icon><Filter /></el-icon>
          <span>{{ $t('uploadPage.Denoising') }}</span>
        </el-menu-item>
      </el-menu>
    </el-header>

    <el-main class="fullscreen-section" v-loading="loading">
      <!-- 注释页面 -->
      <div class="left-container">
        <el-row :gutter="20">
          <!-- 左侧：文件上传 -->
          <el-col :xs="24" :sm="24" :md="14" :lg="14" :xl="14">
            <el-card class="upload-card animate__animated animate__fadeInLeft">
              <el-row :gutter="20" id="upload-row">
                
                <!-- 1. scRNA-seq / sc-seq 文件 (总是显示) -->
                <!-- 使用 uploadColSpan 自动调整宽度 -->
                <el-col :xs="24" :sm="uploadColSpan" :md="uploadColSpan">
                  <el-upload v-model:file-list="scRNASeqFile" class="upload" drag action="" :limit="1" :auto-upload="false">
                    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                    <div class="el-upload__text">{{ $t('uploadPage.Dropfilehereor') }}<em>{{ $t('uploadPage.clicktoupload') }}</em></div>
                    <template #tip>
                      <!-- 提示文案：多模态显示 scRNA-seq，单模态显示 sc-seq -->
                      <div class="el-upload__tip" v-if="currentAlgoType === 'multi'">
                        {{ $t('uploadPage.Upload') }} scRNA-seq {{ $t('uploadPage.file') }} (.h5/.h5ad/.npy)
                      </div>
                      <div class="el-upload__tip" v-else>
                        {{ $t('uploadPage.Upload') }} sc-seq {{ $t('uploadPage.file') }} (.h5/.h5ad/.npy)
                      </div>
                    </template>
                  </el-upload>
                </el-col>

                <!-- 2. scATAC-seq 文件 -->
                <!-- 使用 v-if="showATACSlot" 控制显示 -->
                <el-col :xs="24" :sm="uploadColSpan" :md="uploadColSpan" v-if="showATACSlot">
                  <el-upload v-model:file-list="scATACSeqFile" class="upload" drag action="" :limit="1" :auto-upload="false">
                    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                    <div class="el-upload__text">{{ $t('uploadPage.Dropfilehereor') }}<em>{{ $t('uploadPage.clicktoupload') }}</em></div>
                    <template #tip>
                      <div class="el-upload__tip">{{ $t('uploadPage.Upload') }} scATAC-seq {{ $t('uploadPage.file') }} (.h5/.h5ad/.npy)</div>
                    </template>
                  </el-upload>
                </el-col>

                <!-- 3. Tag 文件 -->
                <!-- 使用 v-if="showTagSlot" 控制显示 -->
                <el-col :xs="24" :sm="uploadColSpan" :md="uploadColSpan" v-if="showTagSlot">
                  <el-upload v-model:file-list="tagFile" class="upload" drag action="" :limit="1" :auto-upload="false">
                    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                    <div class="el-upload__text">{{ $t('uploadPage.Dropfilehereor') }}<em>{{ $t('uploadPage.clicktoupload') }}</em></div>
                    <template #tip>
                      <div class="el-upload__tip">{{ $t('uploadPage.Upload') }} {{ $t('uploadPage.Tag') }} {{ $t('uploadPage.file') }} (.csv/.npy)</div>
                    </template>
                  </el-upload>
                </el-col>

              </el-row>
              <!-- 模型图 -->
              <el-row justify="center" class="image-container" id="image-row">
                <img :src="figure" alt="Model" class="example-image" />
              </el-row>
            </el-card>
          </el-col>

          <!-- 右侧：参数设置 -->
          <el-col :xs="24" :sm="24" :md="10" :lg="10" :xl="10">
            <el-card class="form-card animate__animated animate__fadeInRight" style="height: auto; padding-bottom: 0;" id="model-select">
              <el-form label-width="40%">
                <!-- 模型选择 -->
                <el-form-item :label="$t('uploadPage.ModelSelect')">
                  <el-select v-model="parameters.model" @change="selectModel(parameters.model)" placeholder="Select Model" class="full-width">
                    <el-option 
                      v-for="model in filteredModels" 
                        :key="activeTask === 'annotation' ? model.modelId : model.algorithmName" 
                        :label="activeTask === 'annotation' ? model.modelName : model.algorithmName" 
                        :value="activeTask === 'annotation' ? model.modelName : model.algorithmName" 
                      />
                  </el-select>
                </el-form-item>
                <el-form-item :label="$t('database.models.remark')">
                  {{ selectedModel?.remark }}
                </el-form-item>
              </el-form>
            </el-card>
            <el-card class="form-card animate__animated animate__fadeInRight" id="parameters">
              <el-form label-width="40%">
                <!-- 参数输入框 -->
                <el-alert type="info" show-icon :closable="false" v-if="activeTask === 'annotation'">
                  <p>{{ $t('uploadPage.annoAlart') }}</p>
                </el-alert>
                <br v-if="activeTask === 'annotation'">
                <el-form-item :label="$t('uploadPage.RePretrain')" v-if="selectedModel?.pretrainModel == true&&activeTask == 'training'">
                  <el-switch v-model="pretrain" style="margin-left: auto;"></el-switch>
                </el-form-item>
                <el-form-item :label="$t('uploadPage.PretrainModel')" v-if="selectedModel?.pretrainModel == true&&activeTask == 'training'&&pretrain == false">
                  <el-select v-model="parameters.pretrainModel" placeholder="Select Model" class="full-width">
                    <!-- <el-option v-for="model in filteredModels" :key="model.algorithmName" :label="model.algorithmName" :value="model.algorithmName" /> -->
                     <el-option v-for="model in pretrainableModels" :key="model.modelName" :label="model.modelName" :value="model.modelId" />
                  </el-select>
                </el-form-item>
                <el-form-item v-for="(value, key) in parameterDefaults" :key="key" :label="key">
                  <el-input v-model.number="parameters[key]" :placeholder="value.toString()" class="full-width" />
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 按钮行 -->
      <div class="footer animate__animated animate__fadeInUp">
        <div class="footer-button-row">
          <el-button type="primary" class="footer-action-button" @click="open = true" ref="ref3">{{ $t('uploadPage.Tutorial') }}</el-button>
          <el-button type="warning" class="footer-action-button" @click="handleResetClick">{{ $t('Reset') }}</el-button>
          <el-button type="success" class="footer-action-button" @click="handleUploadClick" id="upload">{{ $t('uploadPage.Upload') }}</el-button>
        </div>
      </div>
    </el-main>
  </div>

  <!-- Element Plus 的引导教程 -->
  <el-tour v-model="open">
    <el-tour-step target="#model-select" :title="$t('uploadPage.ModelSelect')"     :description="$t('uploadPage.Selectmodelhere')" />
    <el-tour-step target="#image-row"    :title="$t('uploadPage.Model')"           :description="$t('uploadPage.Checkthemodelfigure')" />
    <el-tour-step target="#upload-row"   :title="$t('uploadPage.UploadFile')"      :description="$t('uploadPage.Putyourfileshere')" />
    <el-tour-step target="#parameters"   :title="$t('uploadPage.InputParameters')" :description="$t('uploadPage.Inputparametersifnecessary')" />
    <el-tour-step target="#upload"       :title="$t('uploadPage.Upload')"          :description="$t('uploadPage.Clicktoupload')" />
    <el-tour-step target="#WorkSpase"    :title="$t('uploadPage.Results')"         :description="$t('uploadPage.Resultswillbeshownhere')" />
  </el-tour>

  <!-- 任务名输入框 -->
  <el-dialog v-model="showTaskNameDialog" title="Enter Task Name" @close="resetDialog" width="500" max-width="500px" align-center>
    <el-input v-model="taskName" placeholder="Please enter the task name"></el-input>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="showTaskNameDialog = false">{{ $t('Cancel') }}</el-button>
        <el-button type="primary" @click="submitTaskName">{{ $t('Confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import MainHeader from "../components/MainHeader.vue";
import axios from 'axios';
import { ElMessage } from 'element-plus';

export default {
  name: "UploadPage",
  components: {
    MainHeader,
  },
  mounted() {
    this.initData();
    const savedState = localStorage.getItem('sidebarCollapsed');
    if (savedState !== null) {
      this.isCollapsed = savedState === 'true';
    }
  },
  data() {
    return {
      scRNASeqFile: [], // 存储 scRNA-seq 文件的数组  
      scATACSeqFile: [], // 存储 scATAC-seq 文件的数组  
      tagFile: [], // 存储 Tag 文件的数组
      open: false,
      showTaskNameDialog: false, // 控制任务名输入框显示状态
      taskName: "", // 存储任务名称
      models: [],  // 存储数据库中的模型数据
      figure: '', // 选中的模型图片
      parameters: {}, // 选中的模型参数
      parameterDefaults: {}, // 默认参数
      trainedModels: [],
      selectedModel: '',
      loading:false,
      activeTask: 'annotation', // 默认选中的任务
      isCollapsed: false,
      pretrain: false
    };
  },
  methods: {
    handleTaskSelect(task) {
      this.activeTask = task;
    },
    async initData() {
        this.loading = true;
        try {
            // 并行请求：算法列表 + 模型列表
            const [algoRes, modelRes] = await Promise.all([
                axios.get('/api/algorithm/findAll'),
                axios.get('/api/model/findAllModels')
            ]);

            // 1. 处理算法数据
            this.models = algoRes.data.data || [];
            this.models.sort((a, b) => a.algorithmId - b.algorithmId);

            // 2. 处理模型数据
            if (modelRes.data && Array.isArray(modelRes.data.data)) {
                this.trainedModels = modelRes.data.data;
            } else if (Array.isArray(modelRes.data)) {
                this.trainedModels = modelRes.data;
            }

            // 3. 数据都准备好了，触发一次默认选中
            this.setDefaultSelection();

        } catch (error) {
            console.error("Failed to init data:", error);
        } finally {
            this.loading = false;
        }
    },
    setDefaultSelection() {
        // filteredModels 是计算属性，此时已经根据 activeTask 有值了
        if (this.filteredModels && this.filteredModels.length > 0) {
            const firstItem = this.filteredModels[0];
            // 根据任务类型取名
            const name = this.activeTask === 'annotation' ? firstItem.modelName : firstItem.algorithmName;
            
            this.parameters.model = name;
            this.selectModel(name);
        }
    },
    async selectModel(name) {
      if (!name) return;
      
      let targetEntity = null; // 选中的那个东西（模型或算法）
      let algorithmInfo = null; // 对应的算法信息（包含 single/multi 类型）

      // ============ A. 如果是注释任务 (在 trainedModels 里找) ============
      if (this.activeTask === 'annotation') {
        targetEntity = this.trainedModels.find(m => m.modelName === name);
        
        if (targetEntity) {
          // 【核心修复点 1】兼容 algorithmId 和 algorithm_id
          const targetAlgoId = targetEntity.algorithmId || targetEntity.algorithm_id;

          // 【核心修复点 2】使用 String() 转换，防止数字和字符串不匹配
          algorithmInfo = this.models.find(a => 
            String(a.algorithmId) === String(targetAlgoId)
          );
          
          if (!algorithmInfo) {
            console.error(`找不到 ID 为 ${targetAlgoId} 的算法信息，请检查数据库关联`);
          } else {
            console.log("成功关联算法类型:", algorithmInfo.algorithmType);
          }

          // 【核心修复点 3】合并对象
          this.selectedModel = {
            ...targetEntity,  // 先放模型信息
            ...algorithmInfo, // 后放算法信息 (确保 algorithmType 不会被覆盖)
            // 如果模型也有 algorithmType 且为空，可能会覆盖算法的，所以要把算法的放在后面或者显式指定
            algorithmType: algorithmInfo ? algorithmInfo.algorithmType : 'single', 
            isTrainedInstance: true 
          };
        }
      } 
      // ============ B. 如果是训练/降噪任务 (在 models 算法里找) ============
      else {
        targetEntity = this.models.find(m => m.algorithmName === name);
        if (targetEntity) {
          algorithmInfo = targetEntity;
          this.selectedModel = targetEntity; 
        }
      }

      // ============ C. 通用处理 (解析参数 & 加载图片) ============
      if (this.selectedModel && algorithmInfo) {
        const paramObj = {};

        // 1. 解析参数
        let paramSource = "";
        if (this.activeTask === 'annotation') {
           // 优先用模型自带参数，没有则用算法默认参数
           paramSource = this.selectedModel.parameter || algorithmInfo.defaultParameters || "";
           // 注释任务参数通常是 key:value;key:value (分号)
           // 但如果回退到 defaultParameters 可能是逗号，这里做个简单兼容
           const separator = paramSource.includes(';') ? ';' : ',';
           
           if (paramSource) {
             paramSource.split(separator).forEach(p => {
               const [k, v] = p.split(':');
               if(k) paramObj[k.trim()] = isNaN(v) ? v.trim() : parseFloat(v);
             });
           }
        } else {
          // 训练任务：算法默认参数 (逗号)
          paramSource = algorithmInfo.defaultParameters || "";
          if (paramSource) {
            paramSource.split(',').forEach(p => {
              const [k, v] = p.split(':');
              if(k) paramObj[k.trim()] = isNaN(v) ? v.trim() : parseFloat(v);
            });
          }
        }

        // 2. 加载图片
        this.figure = "";
        try {
          const res = await axios.get(`/api/algorithm/getFigure?algorithmId=${algorithmInfo.algorithmId}`);
          if (res.data.code === 200 && res.data.data) {
            this.figure = `data:image/png;base64,${res.data.data}`;
          }
        } catch (error) {
          console.error("加载图片失败", error);
        }

        // 3. 赋值
        this.parameters = { model: name, ...paramObj };
        this.parameterDefaults = paramObj;
      }
    },



    handleResetClick() {
      this.tagFile = [];
      this.scATACSeqFile = [];
      this.scRNASeqFile = [];
      ElMessage.success('Reset success.');
    },
    handleUploadClick() {
      // 检查文件是否为空或类型不正确
      // single(单模态注释) multi(双模态注释) eno(降噪)
      // TODO 下拉框增加一级菜单显示是什么类型的模型
      // 此处单模态模型仅上传一种模态的数据
      // R=RNA A=ATAC T=Label
      //        单模态    多模态    降噪
      // 注释   R/A       R+A      /
      // 训练   R/A+T     R+A+T    /
      // 降噪   /         /        R/A
      
      let requiresScRNASeq = false;
      let requiresScATACSeq = false;
      let requiresTagFile = false;
      const isScRNASeqFileValid = this.scRNASeqFile.length > 0 && this.scRNASeqFile.every(file => file.name.endsWith('.h5') || file.name.endsWith('.h5ad') || file.name.endsWith('.npy'));
      const isScATACSeqFileValid = this.scATACSeqFile.length > 0 && this.scATACSeqFile.every(file => file.name.endsWith('.h5') || file.name.endsWith('.h5ad') || file.name.endsWith('.npy'));
      const isTagFileValid = this.tagFile.length > 0 && this.tagFile.every(file => file.name.endsWith('.npy') || file.name.endsWith('.csv'));

      let isValid = false;
      let errorMessage = '';

      if (this.activeTask === 'annotation') {
        if (this.selectedModel.algorithmType === 'single') {
          requiresScRNASeq = true;// 此处不检查是rna或者atac文件
          isValid = (this.scRNASeqFile.length > 0);
          errorMessage = 'For single-modality annotation, please upload either sc-RNAseq File or sc-ATACseq File.';
        } else if (this.selectedModel.algorithmType === 'multi') {
          requiresScRNASeq = true; requiresScATACSeq = true;
          isValid = (this.scRNASeqFile.length > 0 && this.scATACSeqFile.length > 0);
          errorMessage = 'For multi-modality annotation, please upload both sc-RNAseq File and sc-ATACseq File.';
        }
      } 
      else if (this.activeTask === 'training') {
        if (this.selectedModel.algorithmType === 'single') {
          requiresScRNASeq = true; requiresTagFile = true;
          isValid = (this.scRNASeqFile.length > 0) && this.tagFile.length > 0;
          errorMessage = 'For single-modality training, please upload sc-RNAseq File or sc-ATACseq File and Tag File.';
        } else if (this.selectedModel.algorithmType === 'multi') {
          requiresScRNASeq = true; requiresScATACSeq = true; requiresTagFile = true;
          isValid = (this.scRNASeqFile.length > 0 && this.scATACSeqFile.length > 0) && this.tagFile.length > 0;
          errorMessage = 'For multi-modality training, please upload sc-RNAseq File, sc-ATACseq File, and Tag File.';
        }
      } 
      else if (this.activeTask === 'denoising') {
        isValid = (this.scRNASeqFile.length > 0) && this.tagFile.length === 0;
        requiresScRNASeq = true;
        errorMessage = 'For denoising, please upload either sc-RNAseq File or sc-ATACseq File, but not Tag File.';
      }

      if (!isValid) {
        ElMessage.error(errorMessage);
        return;
      }

      if ((requiresScRNASeq&&!isScRNASeqFileValid) || (requiresScATACSeq&&!isScATACSeqFileValid) || (requiresTagFile&&!isTagFileValid)) {
        ElMessage.error('Incorrect file type. Please upload the correct file types.');
        return;
      }

      // 所有检查通过，显示任务名称输入框
      this.showTaskNameDialog = true;
    },
    async submitTaskName() {
      if (!this.taskName) {
        ElMessage.error('Task name cannot be empty!');
        return;
      }

      // 调用接口检查任务名称是否存在
      const response = await axios.post('/api/checkExistsTaskByTaskName?taskName=' + this.taskName);
      if (response.data.code === 200) {
        // 如果任务名称可用，继续上传文件
        this.UploadFiles();
      } else {
        ElMessage.error('This task name already exists, please enter another name.');
      }
    },
    resetDialog() {
      this.taskName = "";
    },
    // 【新增】分片计算文件 MD5，防止大文件导致浏览器卡死
    computeMD5(file) {
      return new Promise((resolve, reject) => {
        const blobSlice = File.prototype.slice || File.prototype.mozSlice || File.prototype.webkitSlice;
        const chunkSize = 2097152; // 2MB 每片
        const chunks = Math.ceil(file.size / chunkSize);
        let currentChunk = 0;
        const spark = new SparkMD5.ArrayBuffer();
        const fileReader = new FileReader();

        fileReader.onload = function (e) {
          spark.append(e.target.result); // Append array buffer
          currentChunk++;

          if (currentChunk < chunks) {
            loadNext();
          } else {
            resolve(spark.end()); // 完成
          }
        };

        fileReader.onerror = function () {
          reject("MD5 calculation failed");
        };

        function loadNext() {
          const start = currentChunk * chunkSize;
          const end = ((start + chunkSize) >= file.size) ? file.size : start + chunkSize;
          fileReader.readAsArrayBuffer(blobSlice.call(file, start, end));
        }

        loadNext();
      });
    },
async UploadFiles() {
      // 1. 基础校验
      this.loading = true;
      const userData = JSON.parse(sessionStorage.getItem('userData'));
      if (!userData) {
          ElMessage.error("User not logged in");
          this.loading = false;
          return;
      }

      // 2. 准备参数
      const paramString = Object.entries(this.parameters)
        .filter(([key]) => key !== 'model')
        .map(([name, value]) => {
          const formattedValue = typeof value === 'number' ? value : value.toString();
          return `${name}:${formattedValue}`;
        })
        .join(',');

      const task = {
        taskName: this.taskName,
        details : '',
        uploaderId : userData.userId,
        type : this.activeTask + ':' +this.selectedModel.modelType,
        parameters : paramString,
        modelId : this.selectedModel.modelId,
        algorithmId: this.selectedModel.algorithmId, // 确保有这个ID
        rePretrain: this.pretrain
      }

      try {
          // 3. 写入任务表
          // 注意：如果后端做了唯一性校验，重复的任务名会在这里报错，catch 住即可
          const response = await axios.post('/api/insertTask', task);

          if (response.data.code === 200 || response.data.code === 1) {
            
            // 4. 初始化文件表
            await axios.post('/api/insertFile', { taskName: this.taskName });
    
            // 5. 整理文件列表
            const filesToProcess = [
              { file: this.scRNASeqFile[0]?.raw, fileType: 'scRNASeqFile' },
              { file: this.scATACSeqFile[0]?.raw, fileType: 'scATACSeqFile' },
              { file: this.tagFile[0]?.raw, fileType: 'tagFile' }
            ].filter(item => item.file); // 过滤掉空文件
            
            // 6. 并发处理每个文件
            const uploadPromises = filesToProcess.map(async ({ file, fileType }) => {
              try {
                  // --- Step A: 计算 MD5 (使用分片计算，防止卡死) ---
                  console.log(`[1/4] Calculating MD5 for ${fileType}...`);
                  const hash = await this.computeMD5(file);
                  console.log(`[1/4] Hash: ${hash}`);

                  // --- Step B: 秒传检查 ---
                  console.log(`[2/4] Checking existence...`);
                  const formDataCheck = new FormData();
                  formDataCheck.append('taskName', this.taskName);
                  formDataCheck.append('fileType', fileType);
                  formDataCheck.append('hash', hash);

                  // 调用后端 checkAndLinkFile
                  const checkRes = await axios.post('/api/checkAndLinkFile', formDataCheck);

                  // 如果 code 是 200 (或1)，说明文件已存在，后端已完成关联
                  if (checkRes.data.code === 200 || checkRes.data.code === 1) {
                      console.log(`⚡ [Fast Upload] ${fileType} linked successfully.`);
                      return; // 【关键】直接结束，不执行后续加密上传
                  } 
                  
                  // --- Step C: 文件不存在，准备物理上传 ---
                  console.log(`☁️ [Physical Upload] Starting for ${fileType}...`);

                  // 获取加密密钥
                  const { aesKey, iv } = await this.getFixedEncryptionKeys();
                  
                  // 读取并加密 (这里如果文件很大，加密也可能耗时，但这是必要的)
                  const arrayBuffer = await file.arrayBuffer();
                  const encryptedData = await this.aesEncrypt(arrayBuffer, aesKey, iv);
                  const encryptedFile = new Blob([encryptedData]);
                  
                  // --- Step D: 上传文件 ---
                  const formDataUpload = new FormData();
                  formDataUpload.append('file', encryptedFile);
                  formDataUpload.append('taskName', this.taskName);
                  formDataUpload.append('fileType', fileType);
                  formDataUpload.append('hash', hash); 
                  
                  await axios.post('/api/uploadOneFile', formDataUpload);
                  console.log(`✅ [Physical Upload] ${fileType} uploaded.`);

              } catch (err) {
                  console.error(`Error processing ${fileType}:`, err);
                  throw new Error(`Failed to upload ${fileType}`); // 抛出异常让 Promise.all 捕获
              }
            });
    
            // 等待所有文件完成
            await Promise.all(uploadPromises);
    
            // 7. 完成
            this.showTaskNameDialog = false;
            ElMessage.success(this.$t('Taskcreatedsuccessfully') || 'Task created successfully.');
            
            // 清理
            this.tagFile = [];
            this.scATACSeqFile = [];
            this.scRNASeqFile = [];
            this.taskName = ""; 

          } else {
             // 任务创建失败 (例如任务名重复)
             ElMessage.error(response.data.msg || "Failed to create task");
          }
      } catch (e) {
          console.error(e);
          const msg = e.response?.data?.msg || e.message || "Unknown error";
          ElMessage.error("Operation failed: " + msg);
      } finally {
          // 【关键】无论成功失败，必须关闭 loading
          this.loading = false;
      }
    },
    // 获取固定的AES密钥和IV
    async getFixedEncryptionKeys() {
      try {
        // 发送请求到后端接口以获取密钥和IV
        const response = await axios.post('/api/getEncryptionKeys');
        const { aesKeyHex, ivHex } = response.data; // 注意字段名改为Hex后缀
        // console.log('AES Key (Hex):', aesKeyHex);
        // console.log('IV (Hex):', ivHex);
        // 将Hex字符串转换为Uint8Array
        const aesKeyBytes = this.hexToBytes(aesKeyHex);
        const ivBytes = this.hexToBytes(ivHex);
        // 导入密钥
        const aesKey = await crypto.subtle.importKey(
          'raw',
          aesKeyBytes,
          { name: 'AES-GCM', length: 256 },
          true,
          ['encrypt', 'decrypt']
        );
        return { aesKey, iv: ivBytes };
      } catch (error) {
        // 处理错误情况
        console.error('Error fetching encryption keys:', error);
        throw error; // 或者根据需要处理错误
      }
    },
    hexToBytes(hex) {
      const bytes = new Uint8Array(hex.length / 2);
      for (let i = 0; i < bytes.length; i++) {
        bytes[i] = parseInt(hex.substr(i * 2, 2), 16);
      }
      return bytes;
    },
    // AES加密函数
    async aesEncrypt(data, key, iv) {
      const encryptedData = await crypto.subtle.encrypt(
        {
          name: 'AES-GCM',
          iv: iv
        },
        key,
        data
      );
      return encryptedData;
    },
    toggleSidebar() {
      this.isCollapsed = !this.isCollapsed;
      // Store sidebar state in localStorage for persistence
      localStorage.setItem('sidebarCollapsed', this.isCollapsed);
    }
  },
  computed: {
    filteredModels() {
      // 1. 注释任务：显示已训练的模型 (Trained Models)
      if (this.activeTask === "annotation") {
        return this.trainedModels.filter(m => {
          // 需要找到该模型对应的算法，来判断是 single 还是 multi
          const algo = this.models.find(a => a.algorithmId === m.algorithmId);
          if (!algo) return false;
          // 仅显示单模态或多模态
          console.log(algo.algorithmType);
          return algo.algorithmType === "single" || algo.algorithmType === "multi";
        });
      }

      // 2. 训练任务：显示算法 (Algorithms)
      if (this.activeTask === "training") {
        return this.models.filter(model => 
          model.algorithmType === "single" || model.algorithmType === "multi"
        );
      }

      // 3. 降噪任务：显示算法 (Algorithms)
      if (this.activeTask === "denoising") {
        return this.models.filter(model => model.algorithmType === "deno");
      }
      
      return [];
    },
    pretrainableModels() {
    if (!this.selectedModel) return [];
    return this.trainedModels.filter(m => {
      // 假设要求同一种算法训练出来的模型才能作为预训练模型
      return m.algorithmId === this.selectedModel.algorithmId && !!m.pretrainModelPath;
    });
  },
  currentAlgoType() {
      return this.selectedModel?.algorithmType || '';
    },

    // 【新增 2】是否显示 ATAC 上传框
    // 逻辑：只有当算法类型是 'multi' 且 任务是 'training' 或 'annotation' 时显示
    showATACSlot() {
      return this.currentAlgoType === 'multi' && (this.activeTask === 'training' || this.activeTask === 'annotation');
    },

    // 【新增 3】是否显示 Tag 上传框
    // 逻辑：只有 'training' 任务显示
    showTagSlot() {
      return this.activeTask === 'training';
    },

    // 【新增 4】动态计算列宽 (总宽 24)
    // 根据显示的框数量，自动平分宽度
    uploadColSpan() {
      let count = 1; // scRNA (Slot 1) 总是显示
      if (this.showATACSlot) count++;
      if (this.showTagSlot) count++;

      // 移动端(xs)总是占满24，平板/桌面端平分
      return 24 / count;
    }
  },
  watch: {
     activeTask() {
      // 切换任务时，filteredModels 会自动更新
      // 我们只需要重新触发默认选中
      this.parameters.model = ''; // 先清空
      this.selectedModel = null;
      
      // 使用 $nextTick 确保计算属性更新后再选
      this.$nextTick(() => {
          this.setDefaultSelection();
      });
    }
  }
};
</script>

<script setup>
import { UploadFilled } from "@element-plus/icons-vue";
import { ref, onMounted, onUnmounted } from 'vue'; 
import SparkMD5 from "spark-md5";

const open = ref(false);

const isMobile = ref(false);

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768;
};

onMounted(() => {
  checkMobile();
  window.addEventListener('resize', checkMobile);
});

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile);
});
</script>


<style scoped>
/* 容器样式 */
.left-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 1200px;
  margin: auto;
  padding-top: 20px;
}

/* 卡片样式 */
.upload-card, .form-card {
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  margin-bottom: 30px;
}

.upload-card:hover, .form-card:hover {
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.15);
}

/* 上传框样式 */
.upload {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  transition: all 0.3s ease;
  height: 80%;
}

.upload:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.dark-mode .upload:hover {
  background-color: #333;
}

/* 全宽组件 */
.full-width {
  width: 100%;
}

@media (max-width: 768px) {
  .fullscreen-section{
    padding: 10px;
    margin-top: 0;
  }
}
</style>