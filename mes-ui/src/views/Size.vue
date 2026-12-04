<template>
  <div>
    <div class="card">
      <div class="row-actions">
        <el-select v-model="patternId" filterable placeholder="版型" style="width: 280px" @change="load">
          <el-option v-for="item in patterns" :key="item.id" :label="item.patternCode + ' ' + item.patternName" :value="item.id" />
        </el-select>
        <el-button @click="download">下载导入模板</el-button>
        <el-upload :show-file-list="false" :http-request="upload" accept=".xlsx">
          <el-button type="primary" :disabled="!patternId">整表导入</el-button>
        </el-upload>
      </div>
      <p class="hint">一张尺码表对应一个版型。同一张表里「尺码编号 + 落差标签」唯一，例如 42 和 6R。L 瘦长、S 矮胖、R 正常。厘米数按尺码 × 部位存放。</p>
      <el-table :data="rows" size="small">
        <el-table-column label="尺码" width="80"><template slot-scope="{ row }">{{ row.item.sizeCode }}</template></el-table-column>
        <el-table-column label="体型" width="70"><template slot-scope="{ row }">{{ row.item.bodyGroup }}</template></el-table-column>
        <el-table-column label="落差" width="80"><template slot-scope="{ row }">{{ row.item.dropLabel }}</template></el-table-column>
        <el-table-column v-for="part in parts" :key="part.partCode" :label="part.partNameCn">
          <template slot-scope="{ row }">{{ row.measures[part.partCode] }}</template>
        </el-table-column>
      </el-table>
    </div>
    <div class="card">
      <h3>按版型或尺码查厘米数</h3>
      <div class="row-actions">
        <el-input v-model="lookup.patternCode" placeholder="版型编号" style="width: 180px" />
        <el-input v-model="lookup.sizeCode" placeholder="尺码" style="width: 120px" />
        <el-input v-model="lookup.dropLabel" placeholder="落差 6R" style="width: 120px" />
        <el-button type="primary" @click="find">查询 v_size_lookup</el-button>
      </div>
      <el-table :data="found" size="small">
        <el-table-column prop="patternCode" label="版型" width="140" />
        <el-table-column prop="sizeCode" label="尺码" width="80" />
        <el-table-column prop="dropLabel" label="落差" width="80" />
        <el-table-column prop="partNameCn" label="部位" />
        <el-table-column prop="measureCm" label="厘米" width="100" />
        <el-table-column prop="tolerance" label="公差" width="80" />
      </el-table>
    </div>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { patterns: [], patternId: null, parts: [], rows: [], lookup: {}, found: [] } },
  async created() {
    const page = await http.get('/master/patterns', { params: { page: 1, size: 200 } })
    this.patterns = page.records || []
  },
  methods: {
    async load() {
      const data = await http.get('/size-charts', { params: { patternId: this.patternId } })
      this.parts = data.parts || []
      this.rows = data.items || []
      if (data.pattern) this.lookup.patternCode = data.pattern.patternCode
    },
    async download() {
      const blob = await http.get('/size-charts/template', { responseType: 'blob' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = 'size-template.xlsx'
      link.click()
    },
    async upload(option) {
      const data = new FormData()
      data.append('file', option.file)
      await http.post('/size-charts/import', data, { params: { patternId: this.patternId } })
      this.$message.success('尺码表已导入')
      this.load()
    },
    async find() {
      this.found = await http.get('/size/lookup', { params: this.lookup })
    }
  }
}
</script>
