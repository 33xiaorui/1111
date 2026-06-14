<template>
  <canvas ref="canvasRef" class="fixed inset-0 pointer-events-none z-0" />
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let animId = null
let particles = []
let mouse = { x: -999, y: -999 }

const PARTICLE_COUNT = 60
const CONNECT_DIST = 120
const MOUSE_DIST = 150

class Particle {
  constructor(w, h) {
    this.x = Math.random() * w
    this.y = Math.random() * h
    this.vx = (Math.random() - 0.5) * 0.4
    this.vy = (Math.random() - 0.5) * 0.4
    this.r = Math.random() * 2 + 1
    this.alpha = Math.random() * 0.5 + 0.15
    const colors = ['197,165,78', '212,162,78', '142,116,50', '229,217,179']
    this.color = colors[Math.floor(Math.random() * colors.length)]
  }
  update(w, h) {
    const dx = mouse.x - this.x
    const dy = mouse.y - this.y
    const dist = Math.sqrt(dx * dx + dy * dy)
    if (dist < MOUSE_DIST) {
      const force = (MOUSE_DIST - dist) / MOUSE_DIST * 0.02
      this.vx -= dx * force
      this.vy -= dy * force
    }
    this.vx *= 0.99
    this.vy *= 0.99
    this.x += this.vx
    this.y += this.vy
    if (this.x < 0 || this.x > w) this.vx *= -1
    if (this.y < 0 || this.y > h) this.vy *= -1
    this.x = Math.max(0, Math.min(w, this.x))
    this.y = Math.max(0, Math.min(h, this.y))
  }
  draw(ctx) {
    ctx.beginPath()
    ctx.arc(this.x, this.y, this.r, 0, Math.PI * 2)
    ctx.fillStyle = `rgba(${this.color},${this.alpha})`
    ctx.fill()
  }
}

onMounted(() => {
  const canvas = canvasRef.value
  const ctx = canvas.getContext('2d')
  const resize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }
  resize()
  window.addEventListener('resize', resize)

  for (let i = 0; i < PARTICLE_COUNT; i++) {
    particles.push(new Particle(canvas.width, canvas.height))
  }

  const onMove = (e) => {
    mouse.x = e.clientX
    mouse.y = e.clientY
  }
  const onLeave = () => {
    mouse.x = -999
    mouse.y = -999
  }
  window.addEventListener('mousemove', onMove)
  window.addEventListener('mouseleave', onLeave)

  const animate = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    for (const p of particles) {
      p.update(canvas.width, canvas.height)
      p.draw(ctx)
    }
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < CONNECT_DIST) {
          const alpha = (1 - dist / CONNECT_DIST) * 0.12
          ctx.beginPath()
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.strokeStyle = `rgba(197,165,78,${alpha})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }
    animId = requestAnimationFrame(animate)
  }
  animate()

  onUnmounted(() => {
    cancelAnimationFrame(animId)
    window.removeEventListener('resize', resize)
    window.removeEventListener('mousemove', onMove)
    window.removeEventListener('mouseleave', onLeave)
  })
})
</script>
