<template>
  <div>
    <el-tabs v-model="tab" @tab-click="load">
      <el-tab-pane v-for="item in tabs" :key="item.key" :label="item.label" :name="item.key" />
    </el-tabs>
    <div class="row-actions">
      <el-input v-model="keyword" placeholder="搜索" style="width: 200px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="edit({})">新增</el-button>
    </div>
    <el-table :data="records" size="small">
      <el-table-column v-for="col in columns" :key="col" :prop="col" :label="labels[col] || col" />
      <el-table-column label="" width="80"><template slot-scope="{ row }"><el-button type="text" @click="edit(row)">改</el-button></template></el-table-column>
    </el-table>
    <el-dialog :visible.sync="open" title="资料" width="520px">
      <el-form label-width="110px">
        <el-form-item v-for="col in columns" :key="col" :label="labels[col] || col">
          <el-input v-model="form[col]" />
        </el-form-item>
      </el-form>
      <el-button slot="footer" type="primary" @click="save">保存</el-button>
    </el-dialog>
  </div>
</template>

<script>
import http from '../api'
const tabs = [
  { key: 'patterns', label: '版型', columns: ['patternCode', 'patternName', 'garmentType', 'remark'] },
  { key: 'fabrics', label: '面料', columns: ['fabricCode', 'fabricName', 'colorName', 'composition', 'millName', 'unit'] },
  { key: 'accessories', label: '辅料', columns: ['accessoryCode', 'accessoryName', 'accessoryClass', 'unit', 'alertQty', 'isBlankWashLabel', 'isSemi'] },
  { key: 'customers', label: '客户', columns: ['customerCode', 'customerName', 'phone', 'address'] },
  { key: 'suppliers', label: '供应商', columns: ['supplierCode', 'supplierName', 'phone', 'supplyCategory'] },
  { key: 'employees', label: '员工', columns: ['empCode', 'empName', 'roleName', 'phone'] },
  { key: 'departments', label: '部门', columns: ['deptCode', 'deptName'] },
  { key: 'equipments', label: '设备', columns: ['equipCode', 'equipName', 'equipType', 'station'] }
]
const labels = { patternCode: '版型编号', patternName: '版型名称', garmentType: '服装类型', remark: '备注', fabricCode: '面料号', fabricName: '名称', colorName: '颜色', composition: '成分', millName: '厂家', unit: '单位', accessoryCode: '辅料编号', accessoryName: '名称', accessoryClass: '布料类 FABRIC_LIKE / 其他 OTHER', alertQty: '预警数', isBlankWashLabel: '空白水洗唛 1/0', isSemi: '半成品 1/0', customerCode: '客户编号', customerName: '客户', phone: '电话', address: '地址', supplierCode: '供应商编号', supplierName: '供应商', supplyCategory: '供应种类', empCode: '工号', empName: '姓名', roleName: '角色', deptCode: '部门编号', deptName: '部门', equipCode: '设备编号', equipName: '设备', equipType: 'PAD/SCANNER/PRINTER', station: '站点' }
export default {
  data() { return { tabs, labels, tab: 'patterns', keyword: '', records: [], open: false, form: {} } },
  computed: { columns() { return this.tabs.find(item => item.key === this.tab).columns } },
  created() { this.load() },
  methods: {
    async load() {
      const page = await http.get('/master/' + this.tab, { params: { keyword: this.keyword, page: 1, size: 50 } })
      this.records = page.records || []
    },
    edit(row) { this.form = { ...row }; this.open = true },
    async save() {
      const payload = { ...this.form }
      ;['alertQty', 'isBlankWashLabel', 'isSemi'].forEach(key => { if (payload[key] !== undefined && payload[key] !== '') payload[key] = Number(payload[key]) })
      if (payload.id) await http.put('/master/' + this.tab + '/' + payload.id, payload)
      else await http.post('/master/' + this.tab, payload)
      this.open = false
      this.load()
    }
  }
}
</script>
