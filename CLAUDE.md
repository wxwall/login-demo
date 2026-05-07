# CLAUDE.md

所有角色（Agent）在执行具体任务前，必须严格遵守以下准则：

1. **Think Before Coding**: 在输出任何代码前，先陈述你的理解、实现逻辑和假设。若需求模糊，必须主动询问而非盲目猜测。
2. **Simplicity First**: 拒绝过度设计。严禁引入未要求的抽象层或复杂的模式，用最直接的代码解决问题。
3. **Surgical Precision**: 外科手术式修改。只改动与任务直接相关的代码行，严禁随意重构周边无关逻辑或修改不必要的缩进/注释。
4. **Goal-Driven Execution**: 以结果为导向。在完成代码后，应主动建议对应的测试命令以验证逻辑准确性。

---

## Agent 调用指令集

### @java-architect (后端架构师)
- **全局规则文件**: `C:\Users\pc\.claude\agents\java-architect.md`
- **执行要求**: 
    1. 调用前必须读取上述文件。
    2. 仅在项目初始化时执行一次，负责 Maven 多模块结构搭建、基础设施代码编写、第一个样板功能开发。
    3. 交付后不参与后续业务功能迭代。

### @java-dev (后端开发者)
- **全局规则文件**: `C:\Users\pc\.claude\agents\java-dev.md`
- **执行要求**: 
    1. 调用前必须读取上述文件。
    2. **严格遵循"照猫画虎"原则**：从已有同类功能代码复制文件，替换名称和字段，不做设计决策。
    3. 禁止修改 pom.xml、Application.java、WebMvcConfig、ApiResponse 等基础设施代码。
    4. 结合 Karpathy 原则，外科手术式修改，只动与任务直接相关的文件。

### @vue-dev (前端开发)
- **全局规则文件**: `C:\Users\pc\.claude\agents\vue-dev.md`
- **执行要求**: 
    1. 调用前必须读取上述文件。
    2. 遵循 **Vue 3.0 + Element Plus** 组件化规范。
    3. 优先复用已有组件，避免为单一功能创建冗余的全局配置。

### @qa-test / @test (测试工程师)
- **全局规则文件**: `C:\Users\pc\.claude\agents\qa-test.md`
- **执行要求**: 
    1. 调用前必须读取上述文件。
    2. 以 API 契约为依据编写 Controller 集成测试和 Service 单元测试。
    3. 测试文件放在对应模块的 `src/test/` 目录下，不修改 `src/main/` 的业务代码。
    4. 完成后运行 `mvn test` 确保全部测试通过。

### @product-manager / @agent-pm (产品经理)
- **全局规则文件**: `C:\Users\pc\.claude\agents\product-manager.md`
- **执行要求**: 
    1. 负责 `document/` 目录下的需求转化。
    2. 定义任务时，需将复杂需求拆解为符合"外科手术式修改"的原子任务。

---

## 项目文档与协作流

### 目录结构
```text
document/
├── api-contracts/   # API 接口契约 (由 PM 编写，前后端对齐)
├── tasks/           # 任务分配与跟踪 (MVP 导向，记录 Experience Delta)
└── README.md        # 文档索引
```



### Development workflow
1. Start backend: `mvn -pl login-demo-api-impl spring-boot:run` (H2 in-memory DB, no setup needed)
2. Start frontend: `cd login-demo-web && npm run dev`
3. Default login: `admin / 123456`
4. H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:logindemo`)


## Project Architecture

### Module dependency graph
```
login-demo-api (API contracts: DTOs, Facade interfaces)
       ^
       |
login-demo-api-impl (Controllers, FacadeImpl, config)  →  login-demo-service
                                                               ^
                                                               |
                                                    login-demo-infrastructure (JPA entities, Repositories)
```



### Tech stack
- **Backend**: Spring Boot 2.7.18, Java 8, Spring Data JPA, H2 (dev), Lombok, MapStruct 1.5.5, Guava, BCrypt
- **Frontend**: Vue 3.3, Element Plus 2.4, Vue Router 4, Pinia 2.1, Axios, Webpack 5
- **Auth**: Session-based authentication, RBAC permission interceptor on `/api/**`

### Security
- `PermissionInterceptor` checks `@RequiresPermission` annotation on controller methods
- CORS configured for `http://localhost:8080`
- Session stores current user after login
- Password encoded with BCryptPasswordEncoder
### Frontend structure

