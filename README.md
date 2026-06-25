# rushcoupon - 秒券通

基于 Spring Boot + Vue 3 的高并发优惠券秒杀系统，通过 Redis + Lua 原子扣库存、Guava 限流等机制保障秒杀场景下的数据一致性。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.5 |
| ORM | MyBatis（注解方式） |
| 缓存 | Redis（Lettuce） |
| 数据库 | MySQL 8 |
| 限流 | Guava RateLimiter |
| 前端 | Vue 3 + Vite + Axios |

## 项目结构

```
rushcoupon/
├── src/main/java/com/example/rushcoupon/
│   ├── config/CorsConfig.java         # CORS 跨域配置
│   ├── controller/
│   │   ├── CouponController.java      # 优惠券列表 & 初始化库存接口
│   │   └── SeckillController.java     # 秒杀抢券接口
│   ├── entity/
│   │   ├── Coupon.java                # 优惠券实体
│   │   └── Order.java                 # 订单实体
│   ├── job/OrderTimeoutJob.java       # 超时订单取消定时任务
│   ├── mapper/
│   │   ├── CouponMapper.java          # 优惠券 Mapper
│   │   └── OrderMapper.java           # 订单 Mapper
│   ├── service/
│   │   ├── CouponService.java         # 优惠券服务（Redis 锁方案）
│   │   └── SeckillService.java        # 秒杀服务（Lua 脚本方案）
│   ├── util/RateLimitUtil.java        # Guava 限流工具
│   └── RushcouponApplication.java     # 启动类
├── src/main/resources/
│   ├── application.properties         # 应用配置
│   ├── schema.sql                     # 数据库建表 & 测试数据
│   └── scripts/stock_deduct.lua       # Redis Lua 扣库存脚本
└── frontend/                          # Vue 3 前端项目
    └── src/App.vue                    # 秒杀页面组件
```

## 核心设计

### Lua 原子扣库存

在秒杀服务中，使用 Redis 执行 Lua 脚本保证库存扣减的原子性，避免超卖。

### 限流保护

每个优惠券独立配置 Guava RateLimiter（100 QPS），防止瞬时流量压垮系统。

### 超时订单回收

`OrderTimeoutJob` 每 30 秒扫描一次过期未支付订单，自动取消并回补 Redis 库存。

### 用户防重

订单表通过 `user_id + coupon_id` 唯一索引防止同一用户重复抢券。

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0
- Redis 7.0

### 1. 初始化数据库

```sql
source src/main/resources/schema.sql
```

### 2. 修改配置

编辑 `src/main/resources/application.properties`，修改数据库和 Redis 连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3307/rushcoupon
spring.datasource.username=root
spring.datasource.password=root
spring.data.redis.host=localhost
spring.data.redis.port=16379
```

### 3. 启动后端

```bash
./mvnw spring-boot:run
```

后端运行在 `http://localhost:8081`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 5. 初始化库存

访问接口将优惠券库存加载到 Redis：

```
GET http://localhost:8081/api/coupon/init-stock/{couponId}
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/coupon/list` | 获取可用优惠券列表 |
| GET | `/api/coupon/init-stock/{id}` | 初始化优惠券库存到 Redis |
| POST | `/seckill/grab?userId=&couponId=` | 秒杀抢券 |
| POST | `/api/coupon/rush?userId=&couponId=` | 抢券（Redis 锁方案） |

## License

MIT
