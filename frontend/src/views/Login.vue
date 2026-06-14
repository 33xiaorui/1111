<template>
  <div class="min-h-screen flex">
    <div
      ref="panelRef"
      @mousemove="handleMouseMove"
      class="hidden lg:flex lg:w-[520px] bg-[#1C1915] relative overflow-hidden flex-col justify-between p-16"
    >
      <canvas ref="loginCanvasRef" class="absolute inset-0" />
      <div
        class="absolute inset-0 opacity-60 pointer-events-none"
        :style="{ background: `radial-gradient(600px circle at ${mousePos.x}% ${mousePos.y}%, rgba(197,165,78,0.07), transparent 60%)` }"
      />
      <div class="aurora aurora-1"></div>
      <div class="aurora aurora-2"></div>
      <div class="aurora aurora-3"></div>

      <div ref="logoRef" class="relative z-10">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-[#C5A54E] to-[#D4AF37] flex items-center justify-center shadow-lg shadow-[#C5A54E]/20 logo-float">
            <el-icon :size="20" color="#fff"><DataAnalysis /></el-icon>
          </div>
          <span class="font-display text-2xl font-bold text-white tracking-wider">科研经费</span>
        </div>
      </div>

      <div class="relative z-10 text-center">
        <div ref="titleRef" class="font-display text-5xl font-bold text-white tracking-wide mb-3 leading-tight" style="overflow:hidden">
          <span v-for="(char, i) in '科研项目经费管理系统'" :key="i" class="title-char inline-block" style="opacity:0">{{ char }}</span>
        </div>
        <p ref="subtitleRef" class="text-[#8A8278] text-sm tracking-[0.3em] uppercase">Research Fund Management</p>
        <div ref="goldLineRef" class="w-16 h-[1px] bg-[#C5A54E]/40 mx-auto origin-center mt-3" />
        <p ref="taglineRef" class="text-[#A9A39C] text-base leading-relaxed max-w-xs mx-auto mt-6">
          高效科研经费管理与项目审批平台
        </p>
      </div>

      <div ref="footerRef" class="relative z-10">
        <p class="text-[#5A5550] text-xs tracking-[0.2em]">DATABASE APPLICATION COURSE</p>
      </div>
    </div>

    <div class="flex-1 flex items-center justify-center relative overflow-hidden">
      <div class="login-bg-glow login-bg-glow-1"></div>
      <div class="login-bg-glow login-bg-glow-2"></div>
      <div class="w-full max-w-[420px] relative z-10">
        <div class="lg:hidden text-center mb-10">
          <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-[#C5A54E] to-[#D4AF37] flex items-center justify-center shadow-lg shadow-[#C5A54E]/20 mx-auto mb-4">
            <el-icon :size="24" color="#fff"><DataAnalysis /></el-icon>
          </div>
          <h1 class="font-display text-2xl font-bold text-[#1C1915] tracking-wider">科研经费</h1>
          <p class="text-[#8A8278] text-xs tracking-[0.2em] uppercase mt-1">Research Fund Management</p>
        </div>

        <div ref="headingRef" class="mb-10">
          <h2 class="font-display text-3xl font-bold text-[#1C1915]" style="letter-spacing:-0.02em">欢迎登录</h2>
          <p class="text-[#8A8278] text-sm mt-2">请输入账号密码以继续</p>
        </div>

        <form @submit.prevent="handleLogin" class="space-y-6">
          <div ref="field1Ref" class="relative group">
            <div class="input-glow" :class="{ 'input-glow-active': focused === 'username' }"></div>
            <input
              id="username"
              v-model="form.username"
              type="text"
              required
              class="login-input"
              @focus="focused='username'"
              @blur="focused=null"
            />
            <label for="username" class="login-label" :style="labelStyle('username')">用户名</label>
          </div>

          <div ref="field2Ref" class="relative group">
            <div class="input-glow" :class="{ 'input-glow-active': focused === 'password' }"></div>
            <input
              id="password"
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              required
              class="login-input"
              @focus="focused='password'"
              @blur="focused=null"
            />
            <label for="password" class="login-label" :style="labelStyle('password')">密码</label>
            <button type="button" @click="showPassword=!showPassword" class="absolute right-0 top-0 h-14 px-4 text-[#B8B3AC] hover:text-[#6B6560] transition-colors flex items-center">
              <el-icon :size="16"><View v-if="!showPassword" /><Hide v-else /></el-icon>
            </button>
          </div>

          <div ref="btnRef" class="pt-2">
            <button
              type="submit"
              :disabled="loading"
              class="login-btn"
            >
              <span class="login-btn-shine"></span>
              <el-icon v-if="loading" :size="16" class="animate-spin"><Loading /></el-icon>
              {{ loading ? '登录中...' : '登 录' }}
            </button>
          </div>
        </form>

        <div ref="tipRef" class="mt-10 pt-6 border-t border-[#E5E0D5]">
          <p class="text-center text-xs text-[#9C9690] tracking-wide">测试账号：researcher1 / college_admin / school_admin / finance1（密码均为 123456）</p>
        </div>
      </div>
    </div>

    <div ref="curtainRef" class="fixed inset-0 z-[10000] pointer-events-none overflow-hidden bg-[#F5F0E8]">
      <div ref="curtainTop" class="absolute left-0 right-0 top-0 h-1/2 bg-[#F5F0E8]" style="will-change:transform" />
      <div ref="curtainBottom" class="absolute left-0 right-0 bottom-0 h-1/2 bg-[#F5F0E8]" style="will-change:transform" />
      <div ref="curtainContent" class="absolute inset-0 flex flex-col items-center justify-center gap-1">
        <div class="font-display text-5xl font-bold text-[#1C1915]" style="letter-spacing:0.2em">
          <span v-for="(ch, i) in '欢迎回来'" :key="'w'+i" class="inline-block curtain-w-char">{{ ch }}</span>
        </div>
        <div class="text-[#8A8278] text-lg" style="letter-spacing:0.3em">WELCOME BACK</div>
        <div class="flex items-center gap-3 my-2">
          <div class="w-12 h-[1px]" style="background:linear-gradient(90deg,transparent,rgba(197,165,78,0.3))" />
          <div class="w-2.5 h-2.5 border border-[#C5A54E] rotate-45" />
          <div class="w-12 h-[1px]" style="background:linear-gradient(90deg,rgba(197,165,78,0.3),transparent)" />
        </div>
        <div class="w-40 h-[1px] mt-1 origin-center" style="background:linear-gradient(90deg,transparent,#C5A54E,#F0D78C,#C5A54E,transparent)" ref="curtainLine" />
        <div class="text-[#A9A39C] text-xs mt-1" style="letter-spacing:0.4em">RESEARCH FUND MANAGEMENT SYSTEM</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { DataAnalysis, View, Hide, Loading } from '@element-plus/icons-vue'
import gsap from 'gsap'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const showPassword = ref(false)
const focused = ref(null)
const mousePos = reactive({ x: 50, y: 50 })

const panelRef = ref(null)
const loginCanvasRef = ref(null)
const logoRef = ref(null)
const titleRef = ref(null)
const subtitleRef = ref(null)
const goldLineRef = ref(null)
const taglineRef = ref(null)
const footerRef = ref(null)
const headingRef = ref(null)
const field1Ref = ref(null)
const field2Ref = ref(null)
const btnRef = ref(null)
const tipRef = ref(null)
const curtainRef = ref(null)
const curtainTop = ref(null)
const curtainBottom = ref(null)
const curtainContent = ref(null)
const curtainLine = ref(null)

const form = reactive({ username: '', password: '' })

const isFloating = (field) => form[field].length > 0 || focused.value === field

const labelStyle = (field) => {
  const float = isFloating(field)
  return {
    top: float ? '6px' : '18px',
    transform: 'translateY(-50%)',
    fontSize: float ? '11px' : '14px',
    color: float ? '#C5A54E' : '#B8B3AC',
    letterSpacing: float ? '0.1em' : 'normal',
    fontWeight: float ? '500' : '400',
  }
}

const handleMouseMove = (e) => {
  if (!panelRef.value) return
  const rect = panelRef.value.getBoundingClientRect()
  mousePos.x = ((e.clientX - rect.left) / rect.width) * 100
  mousePos.y = ((e.clientY - rect.top) / rect.height) * 100
}

const handleLogin = async () => {
  loading.value = true
  try {
    await userStore.loginAction(form)
    ElMessage.success('登录成功')
    const overlay = curtainRef.value
    if (overlay) {
      overlay.style.display = 'block'
      overlay.style.pointerEvents = 'auto'
      const tl = gsap.timeline()
      tl.to(overlay, { opacity: 1, duration: 0.3 })
      tl.to(curtainContent.value, { y: -30, opacity: 0, duration: 0.4, ease: 'power2.in' }, '+=0.1')
      tl.to(curtainTop.value, { x: '-100%', duration: 0.8, ease: 'power2.inOut' }, '+=0.1')
      tl.to(curtainBottom.value, { x: '100%', duration: 0.8, ease: 'power2.inOut' }, '<')
      tl.call(() => router.push('/dashboard'))
    } else {
      router.push('/dashboard')
    }
  } catch (e) {
    ElMessage.error(e?.message || e?.response?.data?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

function initLoginParticles() {
  const canvas = loginCanvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  let particles = []
  let animId = null

  const resize = () => {
    canvas.width = canvas.parentElement.clientWidth
    canvas.height = canvas.parentElement.clientHeight
  }
  resize()

  for (let i = 0; i < 80; i++) {
    particles.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      vx: (Math.random() - 0.5) * 0.3,
      vy: (Math.random() - 0.5) * 0.3,
      r: Math.random() * 2 + 0.5,
      alpha: Math.random() * 0.6 + 0.1,
      color: ['197,165,78', '212,162,78', '142,116,50', '229,217,179'][Math.floor(Math.random() * 4)],
    })
  }

  const draw = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    for (const p of particles) {
      p.x += p.vx
      p.y += p.vy
      if (p.x < 0 || p.x > canvas.width) p.vx *= -1
      if (p.y < 0 || p.y > canvas.height) p.vy *= -1
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fillStyle = `rgba(${p.color},${p.alpha})`
      ctx.fill()
    }
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 100) {
          ctx.beginPath()
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.strokeStyle = `rgba(197,165,78,${(1 - dist / 100) * 0.1})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }
    animId = requestAnimationFrame(draw)
  }
  draw()

  const onResize = () => resize()
  window.addEventListener('resize', onResize)
  onUnmounted(() => {
    cancelAnimationFrame(animId)
    window.removeEventListener('resize', onResize)
  })
}

onMounted(() => {
  initLoginParticles()

  const ctx = gsap.context(() => {
    const welcomeChars = document.querySelectorAll('.curtain-w-char')
    const diamond = curtainContent.value?.querySelector('.rotate-45')

    const intro = gsap.timeline()
    intro.set(welcomeChars, { opacity: 0, y: 60, rotateX: 80 })
    if (curtainLine.value) intro.set(curtainLine.value, { scaleX: 0 })
    if (diamond) intro.set(diamond, { opacity: 0, scale: 0, rotation: -90 })
    intro.from(welcomeChars, { y: 0, opacity: 1, rotateX: 0, stagger: 0.12, duration: 0.7, ease: 'back.out(2)' })
    if (curtainLine.value) intro.to(curtainLine.value, { scaleX: 1, duration: 0.6, ease: 'power2.inOut' }, '-=0.3')
    if (diamond) intro.to(diamond, { opacity: 1, scale: 1, rotation: 45, duration: 0.5, ease: 'back.out(2)' }, '-=0.3')

    intro.to(curtainContent.value, { y: -30, opacity: 0, duration: 0.4, ease: 'power2.in' }, '+=0.5')
    intro.to(curtainTop.value, { x: '-100%', duration: 0.8, ease: 'power2.inOut' }, '+=0.1')
    intro.to(curtainBottom.value, { x: '100%', duration: 0.8, ease: 'power2.inOut' }, '<')
    intro.to(curtainRef.value, { opacity: 0, duration: 0.3, onComplete: () => { curtainRef.value.style.display = 'none' } }, '-=0.2')

    const formTl = gsap.timeline({ defaults: { ease: 'power3.out' } })
    if (panelRef.value) {
      formTl.set(panelRef.value, { clipPath: 'inset(0 100% 0 0)' })
      formTl.to(panelRef.value, { clipPath: 'inset(0 0% 0 0)', duration: 1.2, ease: 'power4.inOut' })
    }
    if (logoRef.value) formTl.from(logoRef.value, { x: -60, opacity: 0, duration: 0.8 }, '-=0.6')
    const titleChars = titleRef.value?.querySelectorAll('.title-char')
    if (titleChars?.length) {
      formTl.from(titleChars, { y: 40, opacity: 0, stagger: 0.03, duration: 0.6, ease: 'back.out(1.7)' }, '-=0.5')
    }
    if (subtitleRef.value) formTl.from(subtitleRef.value, { y: 15, opacity: 0, duration: 0.5 }, '-=0.2')
    if (goldLineRef.value) formTl.from(goldLineRef.value, { scaleX: 0, duration: 0.6, ease: 'power2.inOut' }, '-=0.2')
    if (taglineRef.value) formTl.from(taglineRef.value, { y: 20, opacity: 0, duration: 0.6 }, '-=0.3')
    if (footerRef.value) formTl.from(footerRef.value, { opacity: 0, duration: 0.5 }, '-=0.2')
    if (headingRef.value) formTl.from(headingRef.value, { y: 20, opacity: 0, duration: 0.6 }, '-=0.5')
    if (field1Ref.value) formTl.from(field1Ref.value, { y: 20, opacity: 0, duration: 0.5 }, '-=0.3')
    if (field2Ref.value) formTl.from(field2Ref.value, { y: 20, opacity: 0, duration: 0.5 }, '-=0.2')
    if (btnRef.value) formTl.from(btnRef.value, { y: 20, opacity: 0, duration: 0.5 }, '-=0.15')
    if (tipRef.value) formTl.from(tipRef.value, { opacity: 0, duration: 0.5 }, '-=0.1')
  })

  return () => ctx.revert()
})
</script>

<style scoped>
.aurora {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.15;
  animation: auroraMove 12s ease-in-out infinite alternate;
  pointer-events: none;
}
.aurora-1 { width: 300px; height: 300px; background: #C5A54E; top: -50px; right: -80px; }
.aurora-2 { width: 200px; height: 200px; background: #6B9E5E; bottom: 20%; left: -60px; animation-delay: -4s; animation-duration: 15s; }
.aurora-3 { width: 150px; height: 150px; background: #D4A24E; bottom: -30px; right: 20%; animation-delay: -8s; animation-duration: 10s; }
@keyframes auroraMove {
  0% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -20px) scale(1.1); }
  66% { transform: translate(-20px, 30px) scale(0.9); }
  100% { transform: translate(10px, -10px) scale(1.05); }
}
.logo-float {
  animation: logoFloat 4s ease-in-out infinite;
}
@keyframes logoFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

.login-bg-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  pointer-events: none;
}
.login-bg-glow-1 { width: 400px; height: 400px; background: rgba(197,165,78,0.08); top: -100px; right: -100px; animation: bgGlow1 10s ease-in-out infinite alternate; }
.login-bg-glow-2 { width: 300px; height: 300px; background: rgba(107,158,94,0.06); bottom: -80px; left: -80px; animation: bgGlow2 12s ease-in-out infinite alternate; }
@keyframes bgGlow1 { from { transform: translate(0,0) scale(1); } to { transform: translate(-40px, 30px) scale(1.2); } }
@keyframes bgGlow2 { from { transform: translate(0,0) scale(1); } to { transform: translate(30px, -40px) scale(1.15); } }

.login-input {
  width: 100%;
  height: 56px;
  padding: 0 16px;
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(8px);
  border: 1.5px solid rgba(229,224,213,0.6);
  border-radius: 12px;
  color: #1C1915;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}
.login-input:focus {
  border-color: #C5A54E;
  box-shadow: 0 0 0 4px rgba(197,165,78,0.1), 0 4px 16px rgba(197,165,78,0.08);
  background: rgba(255,255,255,0.8);
}
.input-glow {
  position: absolute;
  inset: -2px;
  border-radius: 14px;
  opacity: 0;
  transition: opacity 0.4s ease;
  pointer-events: none;
  background: radial-gradient(circle at var(--glow-x, 50%) var(--glow-y, 50%), rgba(197,165,78,0.12) 0%, transparent 60%);
}
.input-glow-active {
  opacity: 1;
}
.login-label {
  position: absolute;
  left: 16px;
  pointer-events: none;
  transition: all 0.3s ease;
}

.login-btn {
  width: 100%;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, #C5A54E, #D4AF37, #C5A54E);
  background-size: 200% 100%;
  color: white;
  font-weight: 600;
  font-size: 14px;
  letter-spacing: 0.15em;
  border: none;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(197,165,78,0.3);
}
.login-btn:hover:not(:disabled) {
  background-position: 100% 0;
  box-shadow: 0 8px 32px rgba(197,165,78,0.4);
  transform: translateY(-1px);
}
.login-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(197,165,78,0.3);
}
.login-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.login-btn-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  animation: btnShine 3s ease-in-out infinite;
}
@keyframes btnShine {
  0%, 70%, 100% { left: -100%; }
  40% { left: 100%; }
}
</style>
