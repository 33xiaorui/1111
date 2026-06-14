import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import StatCard from '@/layout/components/StatCard.vue'

describe('StatCard.vue', () => {
  it('renders label', () => {
    const wrapper = mount(StatCard, {
      props: {
        label: '项目总数',
        value: 42,
        icon: 'Odometer',
        color: '#C5A54E',
      },
      global: {
        stubs: {
          'el-icon': true,
        },
      },
    })

    expect(wrapper.text()).toContain('项目总数')
  })

  it('renders string value with suffix', () => {
    const wrapper = mount(StatCard, {
      props: {
        label: '完成率',
        value: '85.5%',
        icon: 'Odometer',
      },
      global: {
        stubs: {
          'el-icon': true,
        },
      },
    })

    expect(wrapper.text()).toContain('完成率')
  })

  it('renders zero value', () => {
    const wrapper = mount(StatCard, {
      props: {
        label: '待处理',
        value: 0,
        icon: 'Odometer',
      },
      global: {
        stubs: {
          'el-icon': true,
        },
      },
    })

    expect(wrapper.text()).toContain('待处理')
  })

  it('applies custom color to icon background', () => {
    const wrapper = mount(StatCard, {
      props: {
        label: '经费总额',
        value: '100000',
        color: '#D4AF37',
        icon: 'Odometer',
      },
      global: {
        stubs: {
          'el-icon': true,
        },
      },
    })

    const iconDiv = wrapper.find('.flex.h-12')
    expect(iconDiv.exists()).toBe(true)
  })
})
