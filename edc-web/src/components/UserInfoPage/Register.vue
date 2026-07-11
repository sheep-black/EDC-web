<template>
  <el-container style="height: 100vh; display: flex; justify-content: center; align-items: center;" class="my_login">
    <el-card style="width: 460px;">
      <template #header>
        <div style="display: flex; justify-content: center;">
          <span>
            <strong>EDKG-DL Web Register</strong>
          </span>
        </div>
      </template>
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="UserName" prop="username" :rules="rules.username">
          <el-input v-model="form.username" />
        </el-form-item>

        <el-form-item label="Email" prop="email" :rules="rules.email">
          <el-input v-model="form.email" placeholder="example@mail.com" />
        </el-form-item>

        <el-form-item label="Code" prop="verificationCode" :rules="rules.verificationCode">
          <div style="display: flex; gap: 8px; width: 100%;">
            <el-input
                v-model="form.verificationCode"
                placeholder="Verification Code"
                maxlength="6"
                style="flex: 1;"
            />
            <el-button
                type="primary"
                :disabled="codeCountdown > 0 || codeLoading"
                :loading="codeLoading"
                @click="sendCode"
                style="width: 130px;"
            >
              {{ codeCountdown > 0 ? `Resend (${codeCountdown}s)` : 'Send Code' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="Password" prop="password" :rules="rules.password">
          <el-input type="password" v-model="form.password" />
        </el-form-item>

        <el-form-item label="Confirm" prop="confirmPassword" :rules="rules.confirmPassword">
          <el-input type="password" v-model="form.confirmPassword" />
        </el-form-item>

      </el-form>
      <template #footer>
        <el-button type="primary" plain @click="submitForm" style="width: 100%;">Register</el-button>
      </template>
    </el-card>
  </el-container>
</template>

<script setup>
import { ref, onBeforeUnmount } from 'vue';
import axios from 'axios';
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import store from "@/store/index.js";

const form = ref({
  username: '',
  email: '',
  verificationCode: '',
  password: '',
  confirmPassword: ''
});

// ==================== 验证码发送逻辑 ====================
const codeLoading = ref(false);
const codeCountdown = ref(0);
let countdownTimer = null;

// 简单邮箱正则
const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

const sendCode = async () => {
  const email = form.value.email.trim();

  if (!email) {
    ElMessage.warning('Please enter your email first.');
    return;
  }
  if (!emailRegex.test(email)) {
    ElMessage.warning('Please enter a valid email address.');
    return;
  }

  codeLoading.value = true;
  try {
    const res = await axios.post('/sendVerificationCode', { email });
    if (res.data && res.data.success) {
      ElMessage.success('Verification code sent! Please check your inbox.');
      startCountdown(60);
    } else {
      ElMessage.error(res.data?.message || 'Failed to send verification code.');
    }
  } catch (error) {
    const msg = error.response?.data?.message || error.message || 'Network error, please try again.';
    ElMessage.error(msg);
  } finally {
    codeLoading.value = false;
  }
};

const startCountdown = (seconds) => {
  codeCountdown.value = seconds;
  clearInterval(countdownTimer);
  countdownTimer = setInterval(() => {
    codeCountdown.value--;
    if (codeCountdown.value <= 0) {
      clearInterval(countdownTimer);
      countdownTimer = null;
    }
  }, 1000);
};

onBeforeUnmount(() => {
  clearInterval(countdownTimer);
});

// ==================== 表单校验规则 ====================
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('The two passwords do not match!'));
  } else {
    callback();
  }
};

const rules = {
  username: [{ required: true, message: 'Please enter your username', trigger: 'blur' }],
  email: [
    { required: true, message: 'Please enter your email', trigger: 'blur' },
    { type: 'email', message: 'Please enter a valid email address', trigger: 'blur' }
  ],
  verificationCode: [
    { required: true, message: 'Please enter the verification code', trigger: 'blur' },
    { len: 6, message: 'Verification code must be 6 digits', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Please enter your password', trigger: 'blur' },
    { min: 6, message: 'Password must be at least 6 characters', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: 'Please confirm your password', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
};

const formRef = ref(null);

// ==================== 提交注册 ====================
const submitForm = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      const userData = {
        userName: form.value.username,
        email: form.value.email,
        password: form.value.password,
        verificationCode: form.value.verificationCode
      };
      try {
        console.info(userData);
        const response = await axios.post('/register', userData, {
          headers: { 'Content-Type': 'application/json' }
        });
        const data = response.data;
        console.info(data);

        if (data.token) {
          // Auto-login: store token and user info
          localStorage.setItem('token', data.token);
          localStorage.setItem('user', JSON.stringify(data.user));
          axios.defaults.headers.common['Authorization'] = `Bearer ${data.token}`;
          store.commit('auth_success', { token: data.token, user: data.user });
          ElMessage.success('Register Success! Welcome!');
          router.push('/');
        } else {
          ElMessage.success('Register Success!');
          router.push('/Login');
        }
      } catch (error) {
        console.error('Register failed:', error);
        if (error.response && error.response.data && error.response.data.message) {
          ElMessage.error(error.response.data.message);
        } else {
          ElMessage.error('Register Error!');
        }
      }
    } else {
      console.log('error submit!!');
      return false;
    }
  });
};
</script>

<style scoped>
.el-card {
  padding: 20px;
}
.my_login{
  /* 设置图片作为背景 */
  display: flex;
  background-image: url('../../assets/back.png');
  /* 背景设置为覆盖整个容器 */
  min-width: 1080px;
  margin-top: -1%;
  margin-right: -5px;
  margin-left: -5px;
  background-size: cover;
  background-position: center;
}
</style>
