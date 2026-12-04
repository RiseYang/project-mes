<template>
  <div>
    <el-select v-model="productId" filterable placeholder="选择产品" style="width: 320px" @change="load">
      <el-option v-for="item in products" :key="item.id" :label="item.productCode + ' ' + item.productName" :value="item.id" />
    </el-select>
    <div v-if="pack" class="card" style="margin-top: 12px">
      <el-form label-width="110px">
        <el-form-item label="款式"><el-input v-model="pack.styleText" /></el-form-item>
        <el-form-item label="洗唛 MODEL"><el-input v-model="pack.modelText" /></el-form-item>
        <el-form-item label="成分"><el-input v-model="pack.composition" /></el-form-item>
        <el-form-item label="纽扣种类"><el-input v-model="pack.buttonSpec" /></el-form-item>
        <el-form-item label="拉链种类"><el-input v-model="pack.zipperSpec" /></el-form-item>
        <el-form-item label="里布种类"><el-input v-model="pack.liningSpec" /></el-form-item>
        <el-form-item label="洗护"><el-input v-model="pack.careText" /></el-form-item>
      </el-form>
      <h3>规格项（只记种类，不记用量）</h3>
      <el-button size="mini" @click="items.push({ section: 'COMMON', itemCode: '', itemName: '', itemValue: '' })">加一行</el-button>
      <el-table :data="items" size="small">
        <el-table-column label="部位" width="140"><template slot-scope="{ row }"><el-select v-model="row.section"><el-option label="通用" value="COMMON" /><el-option label="上衣" value="JACKET" /><el-option label="裤子" value="TROUSER" /><el-option label="马甲" value="VEST" /></el-select></template></el-table-column>
        <el-table-column label="编码"><template slot-scope="{ row }"><el-input v-model="row.itemCode" /></template></el-table-column>
        <el-table-column label="名称"><template slot-scope="{ row }"><el-input v-model="row.itemName" /></template></el-table-column>
        <el-table-column label="种类"><template slot-scope="{ row }"><el-input v-model="row.itemValue" /></template></el-table-column>
      </el-table>
      <h3>图片：表面主图、里部组合图、分图</h3>
      <el-upload :show-file-list="false" :http-request="upload">
        <el-button size="mini">上传图片</el-button>
      </el-upload>
      <div class="row-actions" style="margin-top: 8px">
        <div v-for="image in images" :key="image.fileUrl" class="card" style="width: 180px">
          <el-select v-model="image.imageType" size="mini">
            <el-option label="表面主图" value="SURFACE" />
            <el-option label="里部组合图" value="INNER" />
            <el-option label="分图" value="DETAIL" />
          </el-select>
          <img :src="image.fileUrl" style="width: 100%; margin-top: 8px" />
        </div>
      </div>
      <el-button type="primary" @click="save">保存资料包</el-button>
    </div>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { products: [], productId: null, pack: null, items: [], images: [] } },
  async created() {
    const page = await http.get('/products', { params: { page: 1, size: 100 } })
    this.products = page.records || []
  },
  methods: {
    async load() {
      const data = await http.get('/products/' + this.productId + '/tech-pack')
      this.pack = data.pack
      this.items = data.items || []
      this.images = data.images || []
    },
    async upload(option) {
      const body = new FormData()
      body.append('file', option.file)
      const saved = await http.post('/files', body)
      this.images.push({ imageType: 'SURFACE', title: option.file.name, fileUrl: saved.url })
    },
    async save() {
      await http.put('/products/' + this.productId + '/tech-pack', { ...this.pack, items: this.items, images: this.images, notes: [] })
      this.$message.success('资料包已保存')
    }
  }
}
</script>
