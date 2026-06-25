<template>
  <div class="page">
    <div class="bg-glow"></div>

    <header class="header">
      <div class="logo">
        <span class="logo-icon">⚡</span>
        <span class="logo-text">秒券通</span>
      </div>
      <p class="subtitle">限时特惠 · 手慢无</p>
    </header>

    <main class="main">
      <div class="section-title">
        <h2>🔥 正在秒杀</h2>
        <p>数量有限，先到先得</p>
      </div>

      <div class="coupon-grid">
        <div
          v-for="coupon in coupons"
          :key="coupon.id"
          class="coupon"
          :class="{ 'coupon--disabled': coupon.remainStock === 0 }"
        >
          <div class="coupon__left">
            <div class="coupon__amount">
              <span class="coupon__symbol">¥</span>
              <span class="coupon__value">{{ coupon.name }}</span>
            </div>
            <div class="coupon__condition">满减优惠券</div>
          </div>

          <div class="coupon__divider">
            <div class="coupon__circle coupon__circle--top"></div>
            <div class="coupon__dash"></div>
            <div class="coupon__circle coupon__circle--bottom"></div>
          </div>

          <div class="coupon__right">
            <div class="coupon__stock">
              <span class="coupon__stock-num">{{ coupon.remainStock }}</span>
              <span class="coupon__stock-text"> / {{ coupon.totalStock }} 张</span>
            </div>
            <div class="coupon__progress">
              <div
                class="coupon__progress-bar"
                :style="{ width: ((coupon.totalStock - coupon.remainStock) / coupon.totalStock * 100) + '%' }"
              ></div>
            </div>
            <button
              @click="grabCoupon(coupon.id)"
              class="coupon__btn"
              :disabled="coupon.remainStock === 0 || isGrabbing"
            >
              {{ coupon.remainStock === 0 ? '已抢光' : '立即抢' }}
            </button>
          </div>
        </div>
      </div>
    </main>

    <Transition name="popup">
      <div v-if="showResult" class="result-popup" @click="showResult = false">
        <div class="result-popup__card" :class="{ 'result-popup__card--success': resultSuccess }">
          <div class="result-popup__icon">
            {{ resultSuccess ? '🎉' : '😢' }}
          </div>
          <div class="result-popup__title">
            {{ resultSuccess ? '恭喜，抢券成功！' : '抢券失败' }}
          </div>
          <div class="result-popup__msg">{{ resultMsg }}</div>
          <button class="result-popup__btn" @click="showResult = false">
            知道了
          </button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const coupons = ref([])
const resultMsg = ref('')
const resultSuccess = ref(false)
const showResult = ref(false)
const isGrabbing = ref(false)

const BASE_URL = 'http://localhost:8081'

onMounted(() => {
  getCouponList()
})

const getCouponList = async () => {
  try {
    const res = await axios.get(`${BASE_URL}/api/coupon/list`)
    coupons.value = res.data.data
  } catch (e) {
    console.error('获取优惠券列表失败', e)
  }
}

const grabCoupon = async (couponId) => {
  if (isGrabbing.value) return
  isGrabbing.value = true

  try {
    const userId = Math.floor(Math.random() * 10000) + 1
    const res = await axios.post(`${BASE_URL}/seckill/grab`, null, {
      params: { userId, couponId }
    })
    if (res.data.code === 200) {
      resultSuccess.value = true
      resultMsg.value = '优惠券已放入您的账户，快去使用吧！'
      getCouponList()
    } else {
      resultSuccess.value = false
      resultMsg.value = res.data.message || '库存不足或已抢过'
    }
  } catch (e) {
    resultSuccess.value = false
    resultMsg.value = '网络错误，请稍后重试'
  } finally {
    isGrabbing.value = false
    showResult.value = true
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  position: relative;
  overflow: hidden;
  padding-bottom: 60px;
}

.bg-glow {
  position: absolute;
  top: -200px;
  left: 50%;
  transform: translateX(-50%);
  width: 800px;
  height: 600px;
  background: radial-gradient(circle, rgba(233, 69, 96, 0.3) 0%, transparent 70%);
  pointer-events: none;
}

.header {
  text-align: center;
  padding: 60px 20px 40px;
  position: relative;
  z-index: 1;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 12px;
}

.logo-icon {
  font-size: 42px;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.logo-text {
  font-size: 40px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b6b, #feca57, #ff6b6b);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: gradientShift 3s ease infinite;
  letter-spacing: 4px;
}

@keyframes gradientShift {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.subtitle {
  color: rgba(255, 255, 255, 0.6);
  font-size: 16px;
  letter-spacing: 8px;
}

.main {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 24px;
  position: relative;
  z-index: 1;
}

.section-title {
  text-align: center;
  margin-bottom: 36px;
}

.section-title h2 {
  color: #fff;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.section-title p {
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
}

.coupon-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.coupon {
  display: flex;
  background: linear-gradient(135deg, #fff5f5 0%, #ffe8e8 100%);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(233, 69, 96, 0.2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.coupon:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 60px rgba(233, 69, 96, 0.3);
}

.coupon--disabled {
  opacity: 0.5;
  filter: grayscale(0.5);
}

.coupon--disabled:hover {
  transform: none;
  box-shadow: 0 10px 40px rgba(233, 69, 96, 0.2);
}

.coupon__left {
  flex: 1;
  padding: 28px 32px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
}

.coupon__left::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23e94560' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
  pointer-events: none;
}

.coupon__amount {
  display: flex;
  align-items: baseline;
  color: #e94560;
  font-weight: 800;
  margin-bottom: 8px;
}

.coupon__symbol {
  font-size: 24px;
  margin-right: 4px;
}

.coupon__value {
  font-size: 56px;
  line-height: 1;
  letter-spacing: -2px;
}

.coupon__condition {
  color: #e94560;
  font-size: 14px;
  opacity: 0.8;
  font-weight: 500;
}

.coupon__divider {
  width: 24px;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.coupon__circle {
  width: 24px;
  height: 24px;
  background: #1a1a2e;
  border-radius: 50%;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}

.coupon__circle--top {
  top: -12px;
}

.coupon__circle--bottom {
  bottom: -12px;
}

.coupon__dash {
  flex: 1;
  width: 2px;
  border-left: 2px dashed rgba(233, 69, 96, 0.3);
  margin: 8px 0;
}

.coupon__right {
  width: 180px;
  padding: 24px;
  background: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
}

.coupon__stock {
  text-align: center;
}

.coupon__stock-num {
  font-size: 28px;
  font-weight: 700;
  color: #e94560;
}

.coupon__stock-text {
  font-size: 13px;
  color: #999;
}

.coupon__progress {
  height: 6px;
  background: #f0f0f0;
  border-radius: 3px;
  overflow: hidden;
}

.coupon__progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #ff6b6b, #e94560);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.coupon__btn {
  width: 100%;
  padding: 12px 0;
  border: none;
  border-radius: 24px;
  background: linear-gradient(135deg, #ff6b6b 0%, #e94560 100%);
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  letter-spacing: 2px;
}

.coupon__btn:hover:not(:disabled) {
  transform: scale(1.02);
  box-shadow: 0 4px 15px rgba(233, 69, 96, 0.4);
}

.coupon__btn:active:not(:disabled) {
  transform: scale(0.98);
}

.coupon__btn:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.result-popup {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  padding: 24px;
}

.result-popup__card {
  background: white;
  border-radius: 24px;
  padding: 48px 40px;
  text-align: center;
  max-width: 360px;
  width: 100%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.result-popup__card--success .result-popup__title {
  color: #27ae60;
}

.result-popup__icon {
  font-size: 64px;
  margin-bottom: 16px;
  animation: bounce 0.6s ease;
}

@keyframes bounce {
  0% { transform: scale(0); }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); }
}

.result-popup__title {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin-bottom: 12px;
}

.result-popup__msg {
  font-size: 14px;
  color: #888;
  margin-bottom: 28px;
  line-height: 1.6;
}

.result-popup__btn {
  width: 100%;
  padding: 14px 0;
  border: none;
  border-radius: 28px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.result-popup__btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.popup-enter-active,
.popup-leave-active {
  transition: all 0.3s ease;
}

.popup-enter-from,
.popup-leave-to {
  opacity: 0;
}

.popup-enter-from .result-popup__card,
.popup-leave-to .result-popup__card {
  transform: scale(0.9);
}

@media (max-width: 600px) {
  .header {
    padding: 40px 20px 30px;
  }

  .logo-text {
    font-size: 32px;
  }

  .coupon {
    flex-direction: column;
  }

  .coupon__divider {
    width: 100%;
    height: 24px;
    flex-direction: row;
  }

  .coupon__circle {
    width: 24px;
    height: 24px;
    top: 50%;
    left: auto;
    transform: translateY(-50%);
  }

  .coupon__circle--top {
    left: -12px;
  }

  .coupon__circle--bottom {
    right: -12px;
    left: auto;
  }

  .coupon__dash {
    width: auto;
    flex: 1;
    height: 2px;
    border-left: none;
    border-top: 2px dashed rgba(233, 69, 96, 0.3);
    margin: 0 8px;
  }

  .coupon__right {
    width: 100%;
    flex-direction: row;
    align-items: center;
    gap: 16px;
  }

  .coupon__stock {
    flex: 1;
    text-align: left;
  }

  .coupon__btn {
    width: auto;
    padding: 10px 24px;
  }
}
</style>
