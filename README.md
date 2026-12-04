# 创慧服饰大货 MES

业务以库 `chuanghui_mes` 的 53 张表和 4 个视图为准。表结构不在本项目里重建。

车间总览：超交期未完工、未结生产单、辅料预警和最近扫码。

![车间总览](docs/images/workshop-board.png)

## 结构

- `mes-gateway`：Spring Cloud Gateway，端口 8080，把 `/api/**` 转到业务服务。
- `mes-service`：Spring Boot + MyBatis-Plus，端口 8081。同一库上的外键放在一个服务里提交，避免把一张生产单拆进多个事务。
- `mes-ui`：Vue 2 + Element UI。
- Redis 缓存尺码查询和超期列表。RabbitMQ 在扫码、库存跌破预警时发 `mes.topic`。本机没开 RabbitMQ 时，业务照常提交，消息会记一条未投递日志。

## 启动

MySQL 8 库名 `chuanghui_mes`，账号 root。把客户端密码写到 `mes-service/src/main/resources/datasource-local.yml`（已在 gitignore 里）：

```yaml
spring:
  datasource:
    password: "你的密码"
```

Redis 在 `127.0.0.1:6379`。

```bash
mvn -pl mes-service -am spring-boot:run
mvn -pl mes-gateway spring-boot:run
cd mes-ui && npm install && npm run dev
```

浏览器打开 `http://127.0.0.1:5173`。右上角选当前员工，扫码、减裁和采购选用都会记下这个人。

员工表为空时，服务第一次启动会写入部门和工号 YG001、YG008–YG015。

## 业务对应

- 产品类别由编号首字母在库里生成。一个产品一个主版型，一个版型可以给多个产品用。
- 尺码表和版型一对一。导入或手录后，按版型、尺码、落差查 `v_size_lookup`。
- 技术资料包、生产单材料行只记种类。用量只在 BOM。空白水洗唛不能进 BOM。
- 同一 BOM 里 `substitute_group` 相同的行可以互换，选用写入 `mes_bom_substitute_log`。
- 一个客人订单可拆多张生产单（空运拆单、布料加裁）。布料减裁只写确认，不新开单。
- 流水号为四位序号接生产单号，例如 `2946NO.455`。工序负责人先填区间，上一扫码工序放行后才能扫。
- 面料按手册入库，出口报关扣米数，结余看 `v_handbook_balance`。
- 超过交货日且未完工的单在总览读取 `v_production_overdue`。
