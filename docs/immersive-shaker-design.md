# 沉浸式雪克壶实现方案

**建议五个流体槽共享 2800 mB，每种原料各有 ±50 mB 的容差，配方上限为 20 份。** 壶按原料分别记录实际毫桶数，封盖时才换算成旧配方使用的份数。冰、陈化材料、染料和额外材料走四个独立物品槽。新壶使用独立注册项和 SBM 渲染，旧 `ShakerPot` 继续供调酒机使用。两条路线读取同一套 `MixingRecipe`。

## 1. 独立注册和 SBM 渲染

在 `MHBlocks`、`MHItems` 和 `MHBlockEntityTypes` 分别注册 `shaker` 方块、同名 `ShakerItem` 和 `shaker_block_entity`，实现类为 `ShakerBlock` 和 `ShakerBlockEntity`。物品堆叠上限为 1。方块负责台面交互，方块实体持有批次数据和两个 Capability。现有 `min3halla:shaker_pot` 的注册、物品数据和机器插槽判断保留。新壶从创造栏取得，方块和物品用 SBM 显示开关盖。配方结算、手持摇晃和装杯是下一阶段。 [物品注册](../src/main/java/cn/jacksigxu/min3halla/init/MHItems.java) · [方块实体注册](../src/main/java/cn/jacksigxu/min3halla/init/MHBlockEntityTypes.java) · [调酒机配料逻辑](../src/main/java/cn/jacksigxu/min3halla/block/entity/DrinkMixerBlockEntity.java)

| 服务端状态 | 台面上的模型 | 第一、第三人称手持模型 | 可做的操作 |
| --- | --- | --- | --- |
| 合盖 | `default` | `default` | 空壶可开盖。已封盖且配方有效的壶可以拿起来摇 |
| 加料中 | `open` | `open_hand` | 放在台面时可加料、取回原料和封盖。拿在手上时可放回台面 |
| 摇好、待倒 | `pour` | `pour` | 手持壶并准备空酒杯后装杯 |

新放下的空壶用 `default`，空手右击打开；手持空壶也可右击空气打开。摇晃期间沿用 `default` 的封盖几何并播放动作，达到配方的摇晃要求并停手后才切 `pour`。`open` 只在方块渲染器里选择，`open_hand` 只在手持渲染中选择。背包、掉落物和展示框仍走基岩模型渲染，未完成时用 `default`，待装杯时用 `pour`。

- **加载资源。** 四个 `.geo.json` 都位于 `models/bedrock/block/`，声明的贴图尺寸以及 `textures/bedrock/block/shaker_pot.png` 都是 64×64。四份模型内部的 geometry identifier 都是 `geometry.unknown`，所以用**完整资源路径**作为缓存键。客户端通过资源重载监听器打开四份资源流，用 SBM 2.6.3 的 `RawResourceLoaders.CLIENT_ONLY_LOADER` 读取 `BedrockModelPOJO`，构造 `BedrockModel` 或带 ItemDisplayContext 变换的 `BedrockModelBase`。在重载时更新模型缓存。`open_hand` 只有 `main` 骨骼，其他三份还有 `cover`。开盖动作应在有 `cover` 的模型上完成关键帧，再切到没有盖子的手持姿势。 [四份模型](../src/main/resources/assets/min3halla/models/bedrock/block/) · [共用贴图](../src/main/resources/assets/min3halla/textures/bedrock/block/shaker_pot.png) · [SBM 2.6.3 资源加载器](https://github.com/MCModderAnchor/SimpleBedrockModel/blob/2.6.3-forge-mc1.20.1/src/main/java/com/github/mcmodderanchor/simplebedrockmodel/v1/resource/RawResourceLoaders.java)
- **方块用 BER。** 在客户端 `EntityRenderersEvent.RegisterRenderers` 注册 `ShakerBlockRenderer`，读取同步的 `OPEN` 方块状态，选择基岩版几何并定位到方块中心。方块用 `ENTITYBLOCK_ANIMATED`，方块模型 JSON 只定义破坏粒子贴图。渲染边界覆盖旁边的盖子和壶顶，碰撞和选取范围仍由 `VoxelShape` 定义。 [Forge 方块实体渲染](https://docs.minecraftforge.net/en/1.20.x/blockentities/ber/)
- **物品用自定义 BEWLR。** 物品模型用 `builtin/entity`。`ShakerItemRenderer` 使用和方块相同的 SBM 模型缓存，由原版 `ItemDisplayContext` 提供变换。对开盖的手持物品使用 `open_hand`，背包、展示框和掉落物显示合盖模型。手持右击空气切换 `BlockStateTag.open`，放置时由 `BlockItem` 应用这个状态。进入动画阶段后可接入 SBM 的第一人称动画接口。 [SBM 2.6.3 第一人称渲染器](https://github.com/MCModderAnchor/SimpleBedrockModel/blob/2.6.3-forge-mc1.20.1/src/main/java/com/github/mcmodderanchor/simplebedrockmodel/v1/client/renderer/AbstractGeoItemRenderer.java) · [Forge 自定义物品渲染](https://docs.minecraftforge.net/en/1.20.1/items/bewlr/)

## 2. 一个流体 Capability，五种原料共享容量

标准 Forge `FluidTank` 只存一种 `FluidStack`，已经有糖浆时，继续注入德尔塔粉末流体会被拒绝。`IFluidHandler` 本身支持多个槽，因此一个 `ForgeCapabilities.FLUID_HANDLER` 足够。给阿德尔糖浆、末影提取物、德尔塔粉末、下界疣香精、高纯卡莫汀分配固定索引，内部用五个整数保存 mB，再由 Handler 将各槽包装成对应的 `FluidStack`。五种身份统一使用 `MHFluid` 已注册的源流体，接收这些流体对应的 `FluidStack`。 [现有流体注册](../src/main/java/cn/jacksigxu/min3halla/init/MHFluid.java) · [Forge IFluidHandler](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/fluids/capability/IFluidHandler.java) · [Forge FluidTank](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/fluids/capability/templates/FluidTank.java)

20 份的标称用量为 2500 mB。五种原料都倒在容差上沿时，合格批次最多需要 **`20 × 125 + 5 × 50 = 2750 mB`**，所以物理容量建议取 **2800 mB**。若希望管道能多注入一些、再由玩家抽回调整，也可以设 **3000 mB**，封盖仍要求每种原料各自满足容差、总份数最多 20。 [Zen Star 配方](../src/main/resources/data/min3halla/recipes/mixing/zen_star.json)

| API | 约定 |
| --- | --- |
| `getTanks` / `getFluidInTank` | 固定返回 5。每个槽展示相应流体的真实毫桶数，返回独立的 `FluidStack`，空槽返回 `EMPTY` |
| `getTankCapacity` | 每个槽报告该原料独占壶时可达的物理容量，首选方案为 2800 mB。通用 `IFluidHandler` 没有共享总容量字段，直接把五个槽上限相加的管道或探针可能显示 14000 mB。壶自己的提示显示实际总量 `/ 2800 mB` 和估算份数 `/ 20 份` |
| `isFluidValid` | 只检查槽索引和允许的流体类型。当前开盖状态和剩余空间由写入方法检查 |
| `fill` | 只在壶放置且开盖时接收。实际接收量取请求量与 `物理容量 − 五槽当前总量` 的较小值，余量留在源容器或管道。达到上限后返回 0 |
| `drain` | 开盖时允许原样取回，用于修正配比。指定流体的版本只抽其对应槽。只给最大量的版本按固定索引找首个非空槽，一次返回一种流体 |

`SIMULATE` 与 `EXECUTE` 走相同的计算，只有执行成功才修改库存、记录投料来源、标记存档脏状态和同步客户端。方向首选上方和四侧，允许 `null` 获得同样受约束的 Handler，底面不接。管道可能缓存 Handler，所以 `fill` 和 `drain` 每次都检查当前状态。搬走、破坏、卸载方块实体时沿用 `LazyOptional` 生命周期进行失效和恢复。 [Forge Capability 生命周期](https://docs.minecraftforge.net/en/1.20.x/datastorage/capabilities/)

玩家手里的量杯或兼容流体容器走同一套容量校验。装料用定向的 `FluidUtil.tryEmptyContainerAndStow`，取回用单独操作，避免通用右击方法优先从壶里抽液体。量杯可以装和倒非 125 mB 倍数的数量。现有原料桶可以用于整桶搬运，细调由量杯或支持部分转移的容器完成。若后续给原料罐加取液入口，每罐按 125 mB 扣料，同时保留旧机器现有的物品输入方式。 [Forge FluidUtil](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/fluids/FluidUtil.java) · [现有原料桶](../src/main/java/cn/jacksigxu/min3halla/init/MHItems.java)

## 3. 物品 Capability 和配方角色

通过 `ForgeCapabilities.ITEM_HANDLER` 暴露四个槽，每槽最多 1 件。物品和毫桶数各自存储，冰块和陈化材料也可在流体已满时加入。

| 槽位 | 可放入的物品 | 匹配旧配方时 |
| --- | --- | --- |
| 冰 | `minecraft:ice` | 第 5 槽，是否存在对应 `ice` |
| 陈化 | `minecraft:redstone` | 第 6 槽，是否存在对应 `age` |
| 染料 | 任一当前 `MixingRecipe.dye` 接受的物品 | 第 7 槽，交给该配方的 `Ingredient.test` |
| 额外材料 | 任一当前 `MixingRecipe.extra` 接受的物品 | 第 8 槽，交给该配方的 `Ingredient.test` |

染料和额外材料的插入条件从当前服务端配方集合获取，保留物品、标签和自定义 `Ingredient` 的匹配行为。玩家只命中一种角色时自动投到对应槽，命中多个角色时通过明确的槽位选择确认。管道按槽索引插入。`alarm_lamp` 的蓝色染料走 `dye`，红色染料走 `extra`，按 `DyeItem` 分类会把红色染料投错。开盖时允许取回误投物品，封盖后禁写。配方重载后，开盖批次使用最新配方验证，已经封好的批次保留封盖时匹配的结果。 [现有配方匹配](../src/main/java/cn/jacksigxu/min3halla/recipe/MixingRecipe.java) · [Alarm Lamp 配方](../src/main/resources/data/min3halla/recipes/mixing/alarm_lamp.json)

## 4. 任意毫桶数如何参与同一套配方

每次倒入或注入都增加**实际毫桶数**。封盖时把同种流体的总量换算到最接近的 125 mB 整数份。每个有原料的槽分别检查 `|实际毫桶数 − 份数 × 125| ≤ 50 mB`。同一种原料无论分几次倒、需要几份，都只享受一次 ±50 mB。0 份要求该槽实际为空，防止误加的原料被直接忽略。

| 目标 | 实际投入 | 各原料绝对误差 | 结果 |
| --- | --- | --- | --- |
| 糖浆 2 份、粉末 1 份 | 244 mB、129 mB | 6 mB、4 mB | 通过 |
| 糖浆 2 份、粉末 1 份 | 280 mB、95 mB | 30 mB、30 mB | 通过 |
| 糖浆 2 份、粉末 1 份 | 301 mB、125 mB | 51 mB、0 mB | 糖浆超出容差 |
| Zen Star，五种各 4 份 | 五种各 550 mB | 每种 50 mB | 通过，总液量 2750 mB |

相邻两档的目标量相差 125 mB，各自放宽 50 mB 后仍无重叠。例如 1 份接受 75–175 mB，2 份接受 200–300 mB，176–199 mB 需要调整。因此同一批流体最多对应一套合格份数。若数据包新增两张本来就能用同一套份数和物品匹配的配方，仍按同一个 `RecipeManager` 的配方选择规则查询。量杯或壶口按原料显示实际 mB、估算份数和超差项。 [Zen Star 配方](../src/main/resources/data/min3halla/recipes/mixing/zen_star.json)

封盖时检查推导后的总份数至多 20，再把五个份数写入临时 `SimpleContainer` 的第 0–4 槽，把四种物品放进第 5–8 槽，调用现有 `MixingRecipe.Type.INSTANCE` 查找结果。这里的原料物品只为兼容旧匹配接口临时构造，实际库存始终是毫桶。`kar = -1` 保持可选酒精量，由量化后的卡莫汀份数写入成品 `Alcohol`，`big` 和 `blend` 沿用配方自身的值。可选卡莫汀的份数上限为 20 减去其他原料的份数，卡莫汀槽使用自己的 ±50 mB 容差。固定用量为 0 的配方仍可通过合法的额外材料匹配，例如 `rum`。现有资源中的 57 个配方文件，固定用量总计都在 20 份以内。 [调酒机的九槽适配](../src/main/java/cn/jacksigxu/min3halla/block/entity/DrinkMixerBlockEntity.java) · [Sugar Rush 配方](../src/generated/resources/data/min3halla/recipes/mixing/sugar_rush.json) · [只用额外材料的 Rum 配方](../src/generated/resources/data/min3halla/recipes/mixing/rum.json)

例如 Sugar Rush 可以用 **244 mB 阿德尔糖浆 + 129 mB 德尔塔粉末 + 0 mB 卡莫汀**。服务端以 `2 + 1 + 0` 份匹配，装杯时消耗壶里实际投入的 373 mB。`superb_basketball` 的四种流体可以按标称用量倒入 2500 mB，然后照常加冰、红石、染料和雪球。若份数、物品或配方无法匹配，保留原料并维持开盖，玩家可以直接修正。 [Superb Basketball 配方](../src/main/resources/data/min3halla/recipes/mixing/superb_basketball.json)

## 5. 拿起、摇晃和结算

方块实体和物品 NBT 共用同一份批次结构，保存五种毫桶数、四个物品槽、盖子状态、封盖时确定的成品和摇晃要求、累计摇晃时间、投料来源。服务端在拿起与放下时一次转移数据。正常破坏时掉落带批次的壶，由一种掉落路径负责保存容器和内容。重新打开尚未摇好的壶时清除封盖快照与摇晃进度，保留实料。只同步客户端绘制和提示需要的数据，模型选择可直接从盖子和待倒状态推导。

装杯时校验壶处于待倒、有空酒杯且仍属于本次操作，再一次性清空批次、扣杯并交付成品与配方容器余项。装杯中途被打断可以重试，同一批次只结算一次。旧配方中有非饮品结果，首版仍按旧壶的出料约定完成这些配方，仅饮品应用品质奖励。首版若落地品质判定，建议记录原料是否曾由外部 Capability 成功注入，区分玩家亲手投料和管道或漏斗供料。手持量杯走带玩家上下文的交互入口，两者共用内部容量和存取校验。 [旧雪克壶装杯逻辑](../src/main/java/cn/jacksigxu/min3halla/item/ShakerPot.java)

## 验证顺序

1. 先验证静态模型。四个状态、左右手、背包和掉落物都能选到预期模型，资源重载后正确更新，同时验证专用服务端能加载注册项。
2. 验证共享容量和容量边界。先注入 1900 mB 糖浆，再请求 1000 mB 粉末流体，2800 mB 的壶在第二次接收 900 mB。模拟操作不改存量，指定类型抽出后能立刻恢复共享空间，已缓存的两种 Handler 在封盖后也无法修改原料。
3. 用 Sugar Rush 验证单槽偏差 50 mB 通过、51 mB 拒绝，以及多个槽同时通过单槽容差时可以封盖。用 Zen Star 验证 2750 mB 仍能匹配 20 份。另测 `575 + 450 + 450 + 450 + 450 mB`，五种原料都在容差内，实际总量只有 2375 mB，封盖时仍应拒绝 21 份。用 Superb Basketball 验证 20 份流体和四个物品槽可同时使用，用 Alarm Lamp 验证两种染料的配方角色，再用 Rum 验证 0 mB 的纯物品配方。
4. 验证拿起、放下、破坏、区块重载、两人同时交互和重复使用装杯。检查原料与成品只转移一次，再回归旧调酒机的配料与旧壶出杯流程。
