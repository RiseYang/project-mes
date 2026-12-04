<template>
  <div>
    <div class="row-actions">
      <el-button type="primary" @click="open = true">新建 BOM</el-button>
      <el-select v-model="bomId" placeholder="选择 BOM" filterable style="width: 280px" @change="load">
        <el-option v-for="item in boms" :key="item.id" :label="item.bomCode + ' ' + item.bomName" :value="item.id" />
      </el-select>
    </div>
    <p class="hint">用量只记在 BOM。空白水洗唛不能加入。同一 substitute_group 的行可以互换，采购选用时记下当时库存。</p>
    <div v-if="detail" class="card">
      <el-table :data="detail.items" size="small">
        <el-table-column prop="lineNo" label="#" width="50" />
        <el-table-column prop="materialCode" label="物料" width="140" />
        <el-table-column prop="materialName" label="名称" />
        <el-table-column prop="usageQty" label="单件用量" width="100" />
        <el-table-column prop="unit" label="单位" width="70" />
        <el-table-column prop="substituteGroup" label="互换组" width="100" />
        <el-table-column label="主料" width="70"><template slot-scope="{ row }">{{ row.isPreferred ? '是' : '备选' }}</template></el-table-column>
      </el-table>
      <h3>加一行用量</h3>
      <el-form inline>
        <el-select v-model="item.accessoryId" clearable filterable placeholder="辅料" style="width: 220px">
          <el-option v-for="row in accessories" :key="row.id" :label="row.accessoryCode + ' ' + row.accessoryName" :value="row.id" />
        </el-select>
        <el-select v-model="item.fabricId" clearable filterable placeholder="面料" style="width: 220px">
          <el-option v-for="row in fabrics" :key="row.id" :label="row.fabricCode + ' ' + row.fabricName" :value="row.id" />
        </el-select>
        <el-input v-model="item.usageQty" placeholder="用量" style="width: 100px" />
        <el-input v-model="item.substituteGroup" placeholder="互换组" style="width: 120px" />
        <el-select v-model="item.preferred" placeholder="主/备" style="width: 100px">
          <el-option :value="1" label="主料" /><el-option :value="0" label="备选" />
        </el-select>
        <el-button type="primary" @click="add">加入</el-button>
      </el-form>
      <h3>采购选用备选</h3>
      <el-form inline>
        <el-input v-model="sub.bomItemId" placeholder="主料行 id" style="width: 120px" />
        <el-input v-model="sub.altItemId" placeholder="备选行 id" style="width: 120px" />
        <el-input v-model="sub.reason" placeholder="原因" style="width: 220px" />
        <el-button @click="pick">记录选用</el-button>
      </el-form>
    </div>
    <el-dialog title="新建 BOM" :visible.sync="open" width="460px">
      <el-form label-width="90px">
        <el-form-item label="类型">
          <el-select v-model="form.bomKind"><el-option label="成品" value="PRODUCT" /><el-option label="半成品" value="SEMI" /></el-select>
        </el-form-item>
        <el-form-item label="产品" v-if="form.bomKind !== 'SEMI'">
          <el-select v-model="form.productId" filterable><el-option v-for="row in products" :key="row.id" :label="row.productCode" :value="row.id" /></el-select>
        </el-form-item>
        <el-form-item label="半成品辅料" v-else>
          <el-select v-model="form.accessoryId" filterable><el-option v-for="row in accessories" :key="row.id" :label="row.accessoryCode" :value="row.id" /></el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.bomName" /></el-form-item>
      </el-form>
      <el-button type="primary" slot="footer" @click="create">保存</el-button>
    </el-dialog>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { boms: [], bomId: null, detail: null, open: false, form: { bomKind: 'PRODUCT' }, item: { preferred: 1 }, sub: {}, products: [], accessories: [], fabrics: [] } },
  async created() {
    this.products = (await http.get('/products', { params: { page: 1, size: 100 } })).records || []
    this.accessories = (await http.get('/master/accessories', { params: { page: 1, size: 200 } })).records || []
    this.fabrics = (await http.get('/master/fabrics', { params: { page: 1, size: 200 } })).records || []
    this.refresh()
  },
  methods: {
    async refresh() { this.boms = await http.get('/boms') },
    async load() { this.detail = await http.get('/boms/' + this.bomId) },
    async create() {
      await http.post('/boms', this.form)
      this.open = false
      this.refresh()
    },
    async add() {
      await http.post('/boms/' + this.bomId + '/items', { ...this.item, usageQty: Number(this.item.usageQty) })
      this.item = { preferred: 1 }
      this.load()
    },
    async pick() {
      await http.post('/boms/substitute', { bomItemId: Number(this.sub.bomItemId), altItemId: Number(this.sub.altItemId), reason: this.sub.reason })
      this.$message.success('已记下当时库存和选用原因')
      this.load()
    }
  }
}
</script>
