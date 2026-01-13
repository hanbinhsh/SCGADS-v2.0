// src/langurage/en.js 
// 定义英文语言包对象
const en = {
  Cancel: 'Cancel',
  Save: 'Save',
  Avatar: 'Avatar',
  UserName: 'User Name',
  Password: 'Password',
  Email: 'Email',
  Phone: 'Phone',
  Enternewpassword: 'Enter new password',
  Operations: 'Operations',
  Download: 'Download',
  Detail: 'Detail',
  Edit: 'Edit',
  Delete: 'Delete',
  Refresh: 'Refresh',
  BatchDelete: 'Batch Delete',
  Notcompletedyet: 'Not completed yet',
  Confirm: 'Confirm',
  Reset: 'Reset',
  Add: 'Add',
  Close: "Close",
  Approve: "Approve",
  Reject: "Reject",
  Yes: "Yes",
  No: "No",
  Warning: "Warning",
  BatchDeleteConfirmation: "Batch Delete Confirmation",
  Loading: "Loading",
  Empty: "Empty",
  Status: "Status",
  Task: "Task",
  Model: "Model",
  Algorithm: "Algorithm",
  BDTip: "Are you sure you want to delete the selected",
  BDTask: "tasks?",
  willbedeleted: "will be deleted",
  Add: "Add",
  managePage:{
    EditUser: "Edit User",
    Enternewpassword: "Enter new password",
    User: "User",
    willbedeleted: "will be deleted",
    Adusers: "Are you sure you want to delete the selected users?",
    RejectConfirmation: "Reject Confirmation",
    Aruser1: "Are you sure you want to reject",
    Aruser2: "\'s application for registration?",

    Company: "Company",
    CompanyName: "Company Name",
    AddCompany: "Add Company",
    AddUserTo: "Add user to",
    SelectUser: "Select User",

    DownloadLogs: "Download Logs",
    ChooseDownloadFormat: "Choose Download Format",
    LogDetail: "Log Detail",

    OptionalFiles: "Optional Files",
    Thefollowingfilesfrom: "The following files from",
    folderareoptionalbutcanbeuploaded: "folder are optional but can be uploaded:",
    EditTaskStatus: "Edit Task Status",
    EditNote: "Note: When setting status completed, end time will be automatically updated.",
    Pleaseinputdetails: "Task details",
    UploadRequiredFiles: "Upload Required Files",
    Task: "Task:",
    Task1: "Task",
    Type: "Type:",
    Pretrain: "Pre-train:",
    AutoProgress: "Auto Progress",
    willbeautoprogressed: "will be auto progressed",
    willbedownloaded: "will be downloaded",
    BEditNote: "Batch Edit Will NOT Upload Files",
    BET: "Batch Edit Tasks",
    SelectStatus: "Select Status",
    NewStatus: "New Status",
    BDownloadTip: "Are you sure to download the selected",
  
    ModelDetails: "Model Details"
  },
  modelPage:{
    SingleModality: "Single",
    MultiModality: "Multi",
    Denoising: "Denoising",
    MyModels: "My Models",
    Models: "Models",
    ModelImage: "Model Image",
    View: "View",
    SingleModalityModels: "Single Modality Models",
    MultiModalityModels: "Multi Modality Models",
    DenoisingModels: "Denoising Models",
    NoModelsFound: "No Models Found",
    UploadModel: "Upload Model",
    Details: "Details",
    ModelType: "ModelType",
    DefaultParameters: "Parameters",
    Remark: "Remark",
    Image: "Image",
    SearchModels: "Search Models",
    Edit: "Edit",
    Pretrain: "Pretrain",
    EditModel: "Edit Model",
    ModelName: "Model Name",
  },
  SystemSettings:{
    tip: "Set Auto Progress OFF if you have not put models online.",
    AutoProgress: "Auto Progress",
    EncryptFiles:"Encrypt Files",
  },
  ModelManage: {
    Figure: "Figure",
    Parameters: "Parameters",
    AddModel: "Add Model",
    NoBaseModel: "Re-Pretrain",
  },
  AlgorithmManage: {
    AddAlgorithm: "Add Algorithm",
  },
  Visualization: {
    Denoising: "Denoising",
    Example: "Example",
    DataVisualization: "Data Visualization",
    Switch: "Switch",
    True: "True",
    Pred: "Pred",
    Label: "Label",
    Position: "Position",
    Settings: "Settings",
    DownloadData: "Download Data",
    DownloadCharts: "Download Charts",
    DownloadReport: "Download Report",
    AxisSettings: "Axis Settings",
    ChartMagnifyRatio: "Chart Magnify Ratio",
    ShowAxis: "Show Axis",
    ShowTicks: "Show Ticks",
    ShowAxisLine: "Show Axis Line",
    ShowLabels: "Show Labels",
    ShowGridLines: "Show Grid Lines",
    Task: "Task",
    failLoad: "result failed to load, please contract to administrator.",
    PretrainResult: 'Pretrain Result',
    TrainResult: 'Train Result', 
    TrainLoss: 'Train Loss',
    ValidationLoss: 'Validation Loss',
    TrainAccuracy: 'Train Accuracy',
    TrainF1: 'Train F1',
    ValidationAccuracy: 'Validation Accuracy',
    ValidationF1: 'Validation F1',
    TrainResultLoadFailed: 'Train ResultLoad Failed',
    Close: 'Close',
    Loss: 'Loss',
    AccuracyF1: 'Accuracy & F1',
  },
  importance: {
    "low": "Low",
    "medium": "Medium",
    "high": "High",
    "unknown": "Unknown"
  },
  uploadPage: {
    Annotation: "Annotation",
    Training: "Training",
    Denoising: "Denoising",
    Dropfilehereor: "Drop file here or ",
    clicktoupload: "click to up load",
    Upload: "Upload",
    file: "file",
    Tag: "Tag",
    Tutorial: "Tutorial",
    annoAlart: "Do not change the parameters if you are using built-in models.",
    ModelSelect: "Model Select",
    Model: "Model",
    UploadFile: "Upload File",
    InputParameters: "Input Parameters",
    Results: "Results",
    Selectmodelhere: "Select model here.",
    Checkthemodelfigure: "Check the model figure.",
    Putyourfileshere: "Put your files here.",
    Inputparametersifnecessary: "Input parameters if necessary.",
    Clicktoupload: "Click to upload.",
    Resultswillbeshownhere: "Results will be shown here.",
    RePretrain: "Re-Pretrain",
    PretrainModel: "Pretrain Model",
    Taskcreatedsuccessfully: "Task created successfully",
  },
  status: {
    Pending: "Pending",
    Processing: "Processing",
    Completed: "Completed",
    Error: "Error",
    Unknown: "Unknown",
  },
  taskType: {
    Singleomic: "Single-omic",
    Multiomics: "Multi-omics",
    Denoising: "Denoising",
    Unknown: "Unknown",
    Annotation: "Annotation",
    Training: "Training",
  },
  workSpace: {
    TaskStatus: "Task Status",
    Expand: "Expand",
    Collapse: "Collapse",
    Expire: "Expire",
    Expired: "Expired",
    Indefinite: "Indefinite",
    CopyLink: 'Copy Link',
    MyModels: "My Models",
    Nomodelsfound: "No models found",
    Norecentcompletedtaskfound: "No recent completed task found",
    Created: "Created",
    Expiration: "Expiration",
    Days: "Days",
    Hours: "Hours",
    Minutes: "Minutes",
    Recipient: "Recipient",
    RecipientPlaceholder: "Username (empty for all users)",
    Company: "Company",
    CompanyPlaceholder: "Company name (empty for all companies)",
    UserNotExist: "User does not exist",
    CompanyNotExist: "Company does not exist",
    Cancel: "Cancel",
    Confirm: "Confirm",
    Tasks: "Tasks",
    Active: "Active", 
    Unknown: "Unknown",
    TaskDetail: "Task Detail",
    LinkCopied: "Link Copied",
  },
  taskManage: {
    Auto: "Auto",
    BatchDownload: "Batch Download",
    BatchEdit: 'Batch Edit',
  },
  database: {
    models: {
      model_id: "Model ID",
      model_name: "Model Name",
      model_type: "Model Type",
      model_path: "Model Storage Path",
      predict_file_path: "Prediction File Storage Path",
      train_file_path: "Training File Storage Path",
      figure_path: "Model Image Storage Path",
      default_parameters: "Default Parameters",
      remark: "Remark",
      extract_labels: "Extract Labels",
      user_name: "Uploader name",
      company_name: "Company Name",
      created_time: "Upload Time",
      pretrain_model: "Pretrain Algorithm",
      base_model: "Pretrain Model",
      pretrain_model_path: "Pretrain Model Path",
      algorithm_name: "Algorithm Name",
    },
    user: {
      user_id: "User ID",
      user_name: "Username",
      psw: "Password",
      email: "Email",
      is_admin: "Is Admin",
      phone: "Phone",
      avatar: "User Avatar",
      is_verified: "Is Verified"
    },
    company: {
      company_id: "Company ID",
      company_name: "Company Name",
    },
    log:{
      action: "Action",
      importance: "Importance",
      timestamp: "Log time",
    },
    task: {
      task_id: "Task ID",
      task_name: "Task Name",
      start_time: "Start Time",
      end_time: "End Time",
      status: "Status",
      details: "Details",
      uploader_id: "Uploader ID",
      type: "Task Type",
      parameters: "Task Parameters",
      model_id: "Model ID",
      re_pretrain: "Re-Pretrain",
    },
    files: {
      file_id: "File ID",
      scRNA_seq_file: "scRNA-seq File Name",
      scATAC_seq_file: "scATAC-seq File Name",
      Tag_file: "Tag File Name",
      task_name: "Task Name"
    },
    result: {
      result_id: "Unique Identifier of File",
      config_file: "config.js File",
      data_file: "data.js File",
      lable_file: "lable.js File",
      task_name: "Corresponding Task"
    },
    fileHashReference: {
      hash: "File Hash",
      file_name: "File Name",
      reference_count: "Reference Count"
    },
    algorithm: {
      algorithm_id: "Algorithm ID",
      algorithm_name: "Algorithm Name",
      algorithm_type: "Algorithm Type",
      predict_file_path: "Predict File Path",
      train_file_path: "Train File Path",
      figure_path: "Figure Path",
      default_parameters: "Default Parameters",
      remark: "Remark",
      created_time: "Created Time",
      user_name: "Upload Username",
      company_name: "Company",
      pretrain_model: "Pretrain Model",
      Edit_Algorithm: "Edit Algorithm",
      AddAlgorithmNote: "Note: The uploaded compressed file will be decompressed to the specified folder in the backend",
      Upload_Algorithm_Package: "Upload Algorithm Package (.zip)",
      BatchDelete_note: "Are you sure you want to delete the selected algorithms?",
      AddSuccess: "Algorithm added successfully",
      BatchDeleteSuccess: "Batch delete completed",
    }
  },
  navigateBar: {
    Login: 'Login',
    Register: 'Register',
    Profile: 'Profile',
    Logout: 'Log out',

    HomeView: 'Home View',
    ManageLogs: 'Log Management',
    Manage: 'Manage',
    ManageUsers: 'User Management',
    ManageCompanys: 'Company Management',
    ManageTasks: 'Task Management',
    ManageModel: 'Model Management',
    SystemSettings: 'System Settings',
    ManageAlgorithm: 'Algorithm Management',
    
    Applications: 'Applications',
    WorkSpace: 'Work Space',
    ModelMarket: "Model Market",
    Upload: 'Upload',
    Virtualization: 'Virtualization',
  },
  homeView: {
    title: 'SCGADS: Smart Computing Genomic Analysis & Display System for Single-cell Data',
    p21title: 'Introduction to Single-Cell Type Annotation',
    p21text: 'Single-cell type annotation is a process in bioinformatics used to classify and identify different cell\
              types within a heterogeneous population at the single-cell level. This is crucial in understanding the\
              complex cellular composition of tissues, organs, and entire organisms. With the advent of high-throughput\
              single-cell sequencing technologies, researchers can now examine the transcriptomic and epigenomic\
              profiles of thousands to millions of cells, gaining deeper insights into cellular diversity,\
              differentiation pathways, and disease mechanisms.',
    p22title: 'What is scRNA-seq?',
    p22text: 'Single-cell RNA sequencing (scRNA-seq) is a powerful technique used to measure the gene expression levels\
              of individual cells. By capturing and sequencing the messenger RNA (mRNA) from single cells, scRNA-seq\
              enables the construction of comprehensive cellular maps, revealing the identities and states of distinct\
              cell types. This technology has revolutionized our understanding of cell differentiation, development, and\
              the molecular basis of diseases. scRNA-seq helps in discovering new cell types, understanding cell-to-cell\
              heterogeneity, and characterizing rare or transient cell populations that might be masked in bulk RNA\
              sequencing approaches.',
    p23title: 'What is scATAC-seq?',
    p23text: 'Single-cell Assay for Transposase-Accessible Chromatin using sequencing (scATAC-seq) is a technique used\
              to analyze the epigenetic landscape of individual cells by mapping open chromatin regions. Unlike\
              scRNA-seq, which focuses on gene expression, scATAC-seq provides information about the accessibility of\
              DNA regions that are potentially regulatory, such as enhancers and promoters. By understanding which\
              regions of the genome are accessible, scATAC-seq helps to elucidate the regulatory mechanisms that control\
              gene expression, providing insights into cell type-specific functions, gene regulatory networks, and the\
              dynamic changes in chromatin states during development or disease progression.',
    
    p31title: 'Integrating scRNA-seq and scATAC-seq for Cell Type Annotation',
    p31text: 'By integrating data from scRNA-seq and scATAC-seq, researchers can achieve a more comprehensive view of\
              cellular identity. scRNA-seq provides detailed insights into the transcriptional state of cells, while\
              scATAC-seq sheds light on the regulatory elements that shape these transcriptional programs. Together,\
              these technologies allow for more accurate annotation of cell types and states, understanding of cellular\
              hierarchies, and identification of key regulatory mechanisms driving cell fate decisions.',
    p32text: 'Single-cell type annotation, using both transcriptomic and epigenomic data, is crucial for\
              advancing our understanding of biology, developing new therapeutic strategies, and personalizing medicine\
              based on the cellular makeup of individual patients.',
    p33text: 'Cell type annotation is paramount for subsequent biomedical research endeavors. Recently, supervised\
              classification methods based on deep learning have demonstrated significant advancements in cell type\
              annotation. However, challenges persist regarding how to efficiently leverage single-cell multi omics data\
              for cell type annotation and interpretation and how to endow models with adaptive generalization\
              capabilities for efficient identification of rare cell types.',
    p34text: 'We introduce scLTH, a methodology for cell type annotation based on single-cell multi-omics data.\
              Leveraging pre-trained cross-attention networks, scLTH facilitates efficient mutual learning and fusion\
              of genetic and epigenetic distributions in single-cell multi-omics data, enabling precise cell type\
              annotation. Predictions conducted by scLTH on single-cell RNA sequencing (scRNA-seq) and single-cell\
              assay for transposase-accessible chromatin sequencing (scATAC-seq) data demonstrate enhanced\
              generalization capacity for the recognition of rare cell types through pre-trained feature fusion\
              extraction and training of classifiers based on fused data inputs.',
    p35text: 'Rigorously conducted experiments on four meticulously curated benchmark datasets illustrate that scLTH\
              surpasses 4 other state-of-the-art baseline models in overall performance. Furthermore, the increase in\
              clustering scores, fused with multi-omics data and extracted by scLTH, is elucidated from the\
              perspective of promoting downstream analysis of single cells, explaining how our model\'s enhancement of\
              cell type annotation performance yields positive effects.',

              
    p41title: 'The workflow of scLTH',
    p411text: 'The SCLTH model adopts a cross-modality latent space alignment strategy to enhance the accuracy of multimodal single-cell type annotation.\
              Phase 1: A KL-divergence-based alignment mechanism is introduced to map the latent representations of scRNA-seq and scATAC-seq into a shared space, enabling better modeling of cross-omics correlations.',
    p412text: 'Phase 2: A multi-head attention-based annotation module is constructed to effectively capture informative features from the fused representation, achieving accurate cell type classification.',
    p42title: 'Comparative analysis results',
    p42text: 'Experimental results demonstrate that SCLTH consistently outperforms existing methods in terms of Accuracy and F1-score across three public multimodal datasets (10X-Multiome, SHARE-seq, and ASAP-seq).\
              Compared to gene marker-based methods like Seurat and supervised models such as CIForm and scTransSort, SCLTH achieves superior performance. For instance, on the 10X-Multiome dataset, SCLTH reached an average Accuracy of 96.9% and an F1-score of 95.4%, ranking first among all evaluated methods.\
              These results verify the effectiveness and robustness of the proposed method for multimodal cell type annotation.',
  },
  profile: {
    EditInformation: 'Edit Information',
  },
  login: {
    SignintoSCGADS: "Sign in to SCGADS",
    Donthaveyouraccountyet: "Don't have your account yet",
    Registernow: "Register now",
    Username: "Username",
    Password: "Password",
    Home: "Home",
    Pleaseinputusername: "Please input username",
    Pleaseinputpassword: "Please input password",
    Incorrect: "The username or password is incorrect, or your request has not been approved by the administrator.",
    Success: "Login successful",
    Verificationsuccessful: "Verification successful!",
    Verificationfailed: "Verification failed!",
    Slide: "Slide to complete the puzzle",
  },
  register: {
    Singup: "Sing up for SCGADS",
    Create: "Create an account to log in to the system",
    Alreadyhaveanaccount: "Already have an account?",
    Signin: "Sign in",
    Account: "Account",
    Information: "Information",
    AgreementT: "Agreement",
    Submit: "Submit",

    UserName: "User Name",
    Password: "Password",
    Confirm: "Confirm",
    Phone: "Phone",
    Email: "Email",
    Agree: "I agree to the ",
    Agreement: "User Agreement",
    and: " and ",
    Privacy: "Privacy Policy",

    Next: "Next Step",
    Previous: "Previous Step",
  }
}
export default en;