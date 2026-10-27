<template>
  <div class="page-container">
    <div class="page-header">
      <h2>商城管理</h2>
    </div>

    <el-tabs v-model="activeTab">
      <!-- 商品管理 -->
      <el-tab-pane label="商品管理" name="item">
        <el-card>
          <div class="toolbar">
            <div class="filters">
              <el-input v-model="query.name" placeholder="商品名称" clearable style="width: 200px" @keyup.enter="loadItems" />
              <el-button type="primary" @click="loadItems">查询</el-button>
            </div>
            <el-button type="primary" :icon="Plus" @click="openAdd">发布商品</el-button>
          </div>

          <el-table v-loading="loading" :data="itemList" style="width: 100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="商品名称" min-width="140" />
            <el-table-column label="价格(元)" width="100">
              <template #default="{ row }">¥{{ fenToYuan(row.price) }}</template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="80" />
            <el-table-column prop="sold" label="销量" width="80" />
            <el-table-column label="抢购" width="90">
              <template #default="{ row }">
                <el-tag v-if="row.isPanic === 1" type="danger" size="small">抢购</el-tag>
                <span v-else class="text-slate-400">普通</span>
              </template>
            </el-table-column>
            <el-table-column label="抢购开始时间" width="170">
              <template #default="{ row }">{{ row.panicStartTime || '-' }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? '上架' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
                  {{ row.status === 1 ? '下架' : '上架' }}
                </el-button>
                <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            class="pagination"
            background
            layout="total, prev, pager, next"
            :total="total"
            :page-size="query.pageSize"
            :current-page="query.pageNum"
            @current-change="handlePageChange"
          />
        </el-card>
      </el-tab-pane>

      <!-- 余额管理 -->
      <el-tab-pane label="余额管理" name="balance">
        <el-card>
          <div class="balance-tip">
            <el-alert type="info" :closable="false" show-icon
              title="调整指定用户余额：正数增加、负数减少（单位：元）。用户余额不足时，减少操作会失败。" />
          </div>
          <el-form :model="balanceForm" label-width="100px" class="balance-form">
            <el-form-item label="用户ID" required>
              <el-input-number v-model="balanceForm.userId" :min="1" :controls="false" style="width: 200px" placeholder="请输入用户ID" />
            </el-form-item>
            <el-form-item label="变动金额" required>
              <el-input-number v-model="balanceForm.amountYuan" :precision="2" :step="10" style="width: 200px" placeholder="正数增加 / 负数减少" />
              <span class="unit-tip">元（{{ balanceForm.amountYuan ? (balanceForm.amountYuan * 100).toFixed(0) : 0 }} 分）</span>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="balanceForm.comment" placeholder="调整原因（可选）" style="width: 300px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="adjusting" @click="handleAdjustBalance">确认调整</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 商品新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editing ? '编辑商品' : '发布商品'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="价格(元)" prop="priceYuan">
          <el-input-number v-model="form.priceYuan" :precision="2" :min="0.01" :step="1" style="width: 200px" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" placeholder="如：数码 / 食品 / 服饰" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="form.brand" placeholder="品牌（可选）" />
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="form.image" placeholder="商品图片链接（可选）" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.spec" placeholder="规格（可选）" />
        </el-form-item>
        <el-divider content-position="left">抢购设置</el-divider>
        <el-form-item label="是否抢购">
          <el-switch v-model="form.isPanic" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item v-if="form.isPanic === 1" label="开始时间">
          <el-date-picker
            v-model="form.panicStartTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择抢购开始时间"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getItemPage, addItem, updateItem, updateItemStatus, deleteItem } from '@/api/mall'
import { adjustBalance } from '@/api/balance'

const activeTab = ref('item')

// 商品列表
const itemList = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ name: '', pageNum: 1, pageSize: 10 })

// 对话框
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  name: '',
  priceYuan: 0,
  stock: 0,
  category: '',
  brand: '',
  image: '',
  spec: '',
  isPanic: 0,
  panicStartTime: null
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  priceYuan: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

// 余额管理
const balanceForm = reactive({ userId: null, amountYuan: 0, comment: '' })
const adjusting = ref(false)

function fenToYuan(fen) {
  if (fen == null) return '0.00'
  return (fen / 100).toFixed(2)
}

async function loadItems() {
  loading.value = true
  try {
    const response = await getItemPage({ ...query, name: query.name || undefined })
    if (response.code === 200) {
      itemList.value = response.data?.records || []
      total.value = response.data?.total || 0
    }
  } catch (e) {
    ElMessage.error('加载商品失败')
  } finally {
    loading.value = false
  }
}

function handlePageChange(p) {
  query.pageNum = p
  loadItems()
}

function resetForm() {
  Object.assign(form, {
    id: null, name: '', priceYuan: 0, stock: 0, category: '',
    brand: '', image: '', spec: '', isPanic: 0, panicStartTime: null
  })
}

function openAdd() {
  editing.value = false
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    priceYuan: row.price / 100,
    stock: row.stock,
    category: row.category,
    brand: row.brand,
    image: row.image,
    spec: row.spec,
    isPanic: row.isPanic === 1 ? 1 : 0,
    panicStartTime: row.panicStartTime
  })
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  const payload = {
    name: form.name,
    price: Math.round(form.priceYuan * 100),
    stock: form.stock,
    category: form.category,
    brand: form.brand,
    image: form.image,
    spec: form.spec,
    status: 1,
    isPanic: form.isPanic,
    panicStartTime: form.panicStartTime || null
  }
  saving.value = true
  try {
    let response
    if (editing.value) {
      payload.id = form.id
      response = await updateItem(payload)
    } else {
      response = await addItem(payload)
    }
    if (response.code === 200) {
      ElMessage.success(editing.value ? '修改成功' : '发布成功')
      dialogVisible.value = false
      loadItems()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 2 : 1
  try {
    const response = await updateItemStatus(row.id, target)
    if (response.code === 200) {
      ElMessage.success('操作成功')
      loadItems()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除商品「${row.name}」吗？`, '提示', { type: 'warning' })
  try {
    const response = await deleteItem(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadItems()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleAdjustBalance() {
  if (!balanceForm.userId) {
    ElMessage.warning('请输入用户ID')
    return
  }
  if (!balanceForm.amountYuan) {
    ElMessage.warning('请输入变动金额')
    return
  }
  adjusting.value = true
  try {
    const response = await adjustBalance({
      userId: balanceForm.userId,
      amount: Math.round(balanceForm.amountYuan * 100),
      comment: balanceForm.comment || undefined
    })
    if (response.code === 200) {
      ElMessage.success('余额调整成功')
      balanceForm.amountYuan = 0
      balanceForm.comment = ''
    } else {
      ElMessage.error(response.message || '调整失败')
    }
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '调整失败')
  } finally {
    adjusting.value = false
  }
}

onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 24px; color: #303133; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.filters { display: flex; gap: 8px; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
.balance-tip { margin-bottom: 16px; }
.balance-form { max-width: 500px; }
.unit-tip { margin-left: 12px; color: #909399; font-size: 13px; }
</style>
