<template>
  <div>
    <div class="row-actions">
      <el-input v-model="keyword" placeholder="产品编号 / 名称 / 版型" style="width: 260px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open = true">新产品</el-button>
    </div>
    <p class="hint">编号首字母决定类别：B 单裤、C 单西服、P 套装、W 单马甲、J 大衣。一个产品只挂一个主版型。</p>
    <el-table :data="records" size="small">
      <el-table-column prop="productCode" label="产品编号" width="140" />
      <el-table-column prop="productName" label="产品名称" />
      <el-table-column prop="productCategory" label="类别" width="100" />
      <el-table-column prop="patternCode" label="版型" width="160" />
      <el-table-column prop="patternName" label="版型名称" />
    </el-table>
    <el-dialog title="新产品" :visible.sync="open" width="480px">
      <el-form label-width="90px">
        <el-form-item label="产品编号"><el-input v-model="form.productCode" /></el-form-item>
        <el-form-item label="产品名称"><el-input v-model="form.productName" /></el-form-item>
        <el-form-item label="主版型">
          <el-select v-model="form.patternId" filterable style="width: 100%">
            <el-option v-for="item in patterns" :key="item.id" :label="item.patternCode + ' ' + item.patternName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button type="primary" @click="create">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { keyword: '', records: [], open: false, patterns: [], form: {} } },
  async created() {
    const page = await http.get('/master/patterns', { params: { page: 1, size: 200 } })
    this.patterns = page.records || []
    this.load()
  },
  methods: {
    async load() {
      const page = await http.get('/products', { params: { keyword: this.keyword, page: 1, size: 50 } })
      this.records = page.records || []
    },
    async create() {
      await http.post('/products', this.form)
      this.open = false
      this.form = {}
      this.$message.success('已建立产品、技术资料包和水洗唛')
      this.load()
    }
  }
}
</script>
