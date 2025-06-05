<!-- <template>
    <div class="full-screen-bg" @click="goToLogin"></div>
  </template>
  
  <script setup>
  import { useRouter } from 'vue-router'
  
  const router = useRouter()
  
  function goToLogin() {
    router.push('/login')
  }
  </script>
  
  <style scoped>
  .full-screen-bg {
    width: 100vw;
    height: 100vh;
    background-image: url('../assets/enter.jpg'); /* 修改为你实际的图片路径 */
    background-size: cover;
    background-position: center;
    cursor: pointer;
  }
  </style>
   -->


   <template>
    <div class="full-screen-bg" @click="goToLogin"></div>
  </template>
  
  <script setup>
  import { useRouter } from 'vue-router'
  
  const router = useRouter()
  
  const goToLogin = () => {
    router.push('/login')
  }
  </script>
  
  <style scoped>
  .full-screen-bg {
    width: 100vw;
    height: 100vh;
    background-image: url('../assets/enter.jpg'); /* 可根据实际路径调整 */
    background-size: cover; /* 确保图片覆盖整个元素，可能会裁剪 */
    background-position: center center; /* 确保图片居中 */
    background-repeat: no-repeat;
    background-attachment: fixed; /* 固定背景，不随滚动条滚动 */
    cursor: pointer;
  }
  </style>
  