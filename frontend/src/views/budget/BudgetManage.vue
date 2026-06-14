<template>
  <div class="space-y-5">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-3">
        <el-button @click="$router.back()" link class="!text-[#9C9690]">返回</el-button>
        <h1 class="page-title">经费预算管理</h1>
      </div>
      <el-button type="primary"  @click="showAdd=true"><el-icon><Plus /></el-icon> 添加预算项</el-button>
    </div>

    <el-table :data="items" stripe border>
      <el-table-column prop="category" label="类别" width="120">
        <template #default="{ row }">{{ categoryMap[row.category] || row.category }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="预算金额" width="150">
        <template #default="{ row }">¥{{ Number(row.amount).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="description" label="说明" min-width="200" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="card-section p-4 mt-4">
      <p class="text-sm text-[#1C1915]">总预算: <span class="font-semibold">¥{{ totalBudget.toLocaleString() }}</span> &nbsp;|&nbsp; 已分配: <span class="font-semibold">¥{{ totalAllocated.toLocaleString() }}</span> &nbsp;|&nbsp; 剩余: <span class="font-semibold text-[#C5A54E]">¥{{ (totalBudget - totalAllocated).toLocaleString() }}</span></p>
    </div>

    <el-dialog v-model="showAdd" :title="editingId ? '编辑预算项' : '添加预算项'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="类别">
          <el-select v-model="form.category">
            <el-option v-for="(label, key) in categoryMap" :key="key" :label="label" :value="key" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd=false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getBudgetItems, addBudgetItem, updateBudgetItem, deleteBudgetItem, getBudgetSummary } from '@/api/budget'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const projectId = route.params.projectId
const items = ref([])
const showAdd = ref(false)
const editingId = ref(null)
const form = reactive({ category: 'TRAVEL', amount: 0, description: '' })
const totalBudget = ref(0)
const categoryMap = { TRAVEL: '差旅费', EQUIPMENT: '设备费', MATERIAL: '材料费', LABOR: '劳务费', MEETING: '会议费', PUBLISH: '出版费', OTHER: '其他' }
const totalAllocated = computed(() => items.value.reduce((sum, i) => sum + Number(i.amount || 0), 0))

const loadData = async () => {
  try {
    items.value = await getBudgetItems(projectId)
    const summary = await getBudgetSummary(projectId)
    totalBudget.value = Number(summary?.totalBudget || 0)
  } catch (e) {}
}

const handleEdit = (row) => {
  editingId.value = row.id
  Object.assign(form, { category: row.category, amount: row.amount, description: row.description })
  showAdd.value = true
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除？', '提示')
    await deleteBudgetItem(id, projectId); ElMessage.success('删除成功'); loadData()
  } catch (e) {}
}

const handleSave = async () => {
  try {
    if (editingId.value) {
      await updateBudgetItem(editingId.value, form)
    } else {
      await addBudgetItem(projectId, form)
    }
    ElMessage.success('保存成功')
    showAdd.value = false
    editingId.value = null
    Object.assign(form, { category: 'TRAVEL', amount: 0, description: '' })
    loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>
