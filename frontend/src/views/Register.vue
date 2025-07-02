<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h2>注册账号</h2>
        <p>欢迎注册破壁计划职业兴趣问答网站~</p>
      </div>
      
      <el-form :model="registerForm" :rules="rules" ref="registerFormRef" class="register-form">
        <el-form-item prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="用户名" 
            prefix-icon="User"
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="Lock"
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            prefix-icon="Lock"
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="email">
          <el-input 
            v-model="registerForm.email" 
            placeholder="邮箱" 
            prefix-icon="Message"
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="studentId">
          <el-input 
            v-model="registerForm.studentId" 
            placeholder="学号" 
            prefix-icon="Ticket"
          ></el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            :loading="loading" 
            class="register-button" 
            @click="handleRegister"
          >注册</el-button>
        </el-form-item>
        
        <div class="register-options">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export default {
  name: 'Register',
  setup() {
    const store = useStore()
    const router = useRouter()
    const registerFormRef = ref(null)
    
    const registerForm = reactive({
      username: '',
      password: '',
      confirmPassword: '',
      email: '',
      studentId: ''
    })
    
    const validatePass = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请输入密码'))
      } else {
        if (registerForm.confirmPassword !== '') {
          registerFormRef.value.validateField('confirmPassword')
        }
        callback()
      }
    }
    
    const validatePass2 = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'))
      } else if (value !== registerForm.password) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, validator: validatePass, trigger: 'blur' },
        { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, validator: validatePass2, trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱地址', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
      ],
      studentId: [
        { required: true, message: '请输入学号', trigger: 'blur' },
        { pattern: /^\d{7,12}$/, message: '学号格式不正确', trigger: 'blur' }
      ]
    }
    
    const loading = computed(() => store.state.loading)
    
    // const handleRegister = () => {
    //   registerFormRef.value.validate(async (valid) => {
    //     if (!valid) return
    //
    //     try {
    //       // 移除确认密码字段，后端不需要
    //       const { confirmPassword, ...userData } = registerForm
    //
    //       await store.dispatch('register', userData)
    //       ElMessage.success('注册成功，请登录')
    //       router.push('/login')
    //     } catch (error) {
    //       ElMessage.error(error.response?.data?.message || '注册失败，请稍后再试')
    //     }
    //   })
    // }
    const handleRegister = () => {
      registerFormRef.value.validate((valid) => {
        if (!valid) return;

        // 模拟后端注册成功
        setTimeout(() => {
          console.log('模拟注册数据:', registerForm);
          ElMessage.success('注册成功，请登录');
          router.push('/login');
        }, 1000);
      });
    }


    return {
      registerFormRef,
      registerForm,
      rules,
      loading,
      handleRegister
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
  position: absolute; /* 强制定位 */
  top: 0;
  left: 0;
  background: linear-gradient(135deg, #a3c791 0%, #b8cc8b 50%, #ddd27f 100%);
}

.register-box {
  width: 400px;
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header h2 {
  font-size: 28px;
  color: #333;
  margin-bottom: 10px;
}

.register-header p {
  font-size: 16px;
  color: #666;
}

.register-form {
  margin-top: 20px;
}

.register-button {
  width: 100%;
  padding: 12px 0;
  font-size: 16px;
}

.register-options {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 15px;
}

.register-options a {
  color: #409eff;
  text-decoration: none;
  margin-left: 5px;
}
</style>