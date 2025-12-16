<template>
  <div class="home-container">
    <nav1 />
    <nav2 />

    <div class="main-content">
      <section class="hero-section">
        <div class="hero-overlay">
          <div class="ai-icon-wrapper" @click="goToDoctor">
             <img src="@/assets/images/cat/AIdoctor_cat.png" alt="AI诊断" class="ai-img" />
          </div>
          <h1>智能喵医诊断</h1>
          <p class="ai-desc">AI 智能分析 · 精准诊断 · 在线问诊</p>
        </div>
      </section>

    <section class="feature-section">
        <div class="card card-illness" @click="router.push('/findIllness')">
          <div class="card-text">
            <h2>疾病管理</h2>
            <p>实时掌握猫咪健康状态，<br>科学分析病症趋势</p>
          </div>
          <div class="card-image-wrapper">
            <img src="@/assets/images/cat/illness_cat.png" loading="lazy" />
          </div>
        </div>

        <div class="card card-medicine" @click="router.push('/findMedicines')">
          <div class="card-text">
            <h2>药品管理</h2>
            <p>智能管理药品库存，<br>精准推荐配药方案</p>
          </div>
          <div class="card-image-wrapper">
            <img src="@/assets/images/cat/medicine_cat.png" loading="lazy" />
          </div>
        </div>
      </section>

      <section class="article-section">
        <h2>养宠百科 · 精选推荐</h2>
        <div class="article-list">
          <div class="article-card" v-for="(item, i) in articles" :key="i" @click="router.push('/news')">
            <img :src="item.img" loading="lazy" />
            <div class="article-info">
              <h3>{{ item.title }}</h3>
              <p>{{ item.desc }}</p>
              <div class="article-meta">
                <span>{{ item.year }}</span><span>{{ item.time }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <buttom2 />
  </div>
</template>

<script setup>
import nav1 from '@/components/nav1.vue'
import nav2 from '@/components/nav2.vue'
import buttom2 from '@/components/buttom2.vue'
import { useRouter } from 'vue-router'
import { Right } from '@element-plus/icons-vue'

const router = useRouter()
const goToDoctor = () => router.push('/doctor')

// 数据已更新为猫咪相关内容
const articles = [
  {
    title: '新手养猫：必备疫苗科普',
    desc: '猫三联是什么？狂犬疫苗什么时候打？',
    img: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=2043&auto=format&fit=crop',
    year: '2025',
    time: '10:00',
  },
  {
    title: '猫咪营养学：如何挑选猫粮',
    desc: '学会看配料表，避开诱食剂陷阱，科学喂养。',
    img: 'https://images.unsplash.com/photo-1583337130417-3346a1be7dee?q=80&w=2688&auto=format&fit=crop',
    year: '2024',
    time: '14:30',
  },
  {
    title: '读懂猫咪的肢体语言',
    desc: '尾巴竖起还是炸毛？带你了解喵星人的情绪。',
    img: 'https://images.unsplash.com/photo-1573865526739-10659fec78a5?q=80&w=2515&auto=format&fit=crop',
    year: '2025',
    time: '09:15',
  },
  {
    title: '常见猫咪泌尿系统疾病预防',
    desc: '多喝水是关键，如何诱导不爱喝水的猫咪？',
    img: 'https://images.unsplash.com/photo-1533738363-b7f9aef128ce?q=80&w=2535&auto=format&fit=crop',
    year: '2024',
    time: '18:20',
  },
]
</script>

<style scoped>
/* 全局容器：暖色调背景 */
.home-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  /* 这里的背景色改为非常浅的暖米色，不再是冷色渐变 */
  background: #FFFBF5;
  font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
}

/* 顶部 Hero 区域 */
.hero-section {
  height: 75vh;
  display: flex;
  justify-content: center;
  align-items: center;
  text-align: center;
  /* 确保此处引用了那张温馨的猫咪背景图 */
  background: url('@/assets/images/cat/background_cat.jpg') no-repeat center center / cover;
}

.hero-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.hero-overlay h1 {
  font-size: 42px;
  /* 标题颜色改为深焦糖色/深棕色 */
  color: #4E342E;
  margin: 25px 0 10px;
  font-weight: 800;
  letter-spacing: 2px;
}

.ai-desc {
  font-size: 18px;
  /* 副标题颜色改为暖灰色 */
  color: #795548;
  font-weight: 500;
}

.ai-icon-wrapper {
  width: 180px;
  height: 180px;
  border-radius: 50%; /* 变成圆形 */
  cursor: pointer;
  background: #fff;
  padding: 0; /* 注意：如果有白色背景图，建议把 padding 设为 0，让图片填满 */

  /* 暖橙色光晕 */
  box-shadow: 0 0 0 10px rgba(230, 169, 114, 0.3), 0 10px 30px rgba(184, 134, 11, 0.2);
  transition: transform 0.3s ease;

  display: flex;
  justify-content: center;
  align-items: center;

  /* 关键修改 1：加上这一行，切除所有溢出圆形的方角 */
  overflow: hidden;
}

.ai-img {
  width: 100%;
  height: 100%;
  /* 关键修改 2：使用 cover 让图片充满容器，且不会变形 */
  object-fit: cover;
  /* 关键修改 3：给图片自己也加上圆角，双重保险 */
  border-radius: 50%;
}

.ai-icon-wrapper:hover {
  transform: scale(1.05);
  box-shadow: 0 0 0 12px rgba(230, 169, 114, 0.5), 0 15px 40px rgba(184, 134, 11, 0.3);
}

.feature-section {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 30px;
  margin-top: -80px;
  padding: 20px 40px;
  position: relative;
  z-index: 2;
}

.card {
  /* 固定宽度和高度，或根据需要调整 */
  width: 520px;
  height: 240px;
  background: #ffffff;
  border-radius: 20px;
  /* 关键：设置 display flex 让左右子元素自动排列 */
  display: flex;
  flex-direction: row;
  /* 关键：去掉 padding，让右侧背景能顶到边 */
  padding: 0;
  box-shadow: 0 10px 25px rgba(139, 115, 85, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  overflow: hidden; /* 确保圆角内的背景不溢出 */
}
.card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(139, 115, 85, 0.15);
}

/* 左侧卡片：疾病管理 (温馨白底风格) */
.card-illness {
  background: #ffffff;
  border: 1px solid #f3e5d8;
}
.card-illness h2 {
  color: #4E342E;
  font-size: 24px;
  margin-bottom: 8px;
}
.card-illness p {
  color: #8D6E63;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 15px;
}
/* --- 左侧文字部分 (5/8) --- */
.card-text {
  flex: 5; /* 占据 5 份宽度 */
  display: flex;
  flex-direction: column;
  justify-content: center; /* 垂直居中 */
  padding: 0 0 0 40px; /* 左侧留白 */
  /* 如果您希望文字水平也居中，请加 align-items: center; text-align: center; */
  /* 根据参考图通常是左对齐，这里保持左对齐视觉效果更好 */
  align-items: flex-start;
  text-align: left;
}

.card-text h2 {
  font-size: 28px; /* 字体加大 */
  margin-bottom: 15px;
  font-weight: 800;
  color: #3E2723; /* 深褐色标题 */
  letter-spacing: 1px;
}
.card-text p {
  font-size: 16px; /* 描述字体加大 */
  line-height: 1.6;
  color: #8D6E63;
  max-width: 90%;
}
/* --- 右侧图片容器部分 (3/8) --- */
.card-image-wrapper {
  flex: 3; /* 占据 3 份宽度 */
  height: 100%; /* 上下填满 */
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.card-image-wrapper img {
  width: 85%; /* 图片大小，留一点边距以免太满 */
  height: auto;
  object-fit: contain;
  transition: transform 0.5s ease;
}
.card:hover .card-image-wrapper img {
  transform: scale(1.1) rotate(2deg);
}

/* --- 针对不同卡片的配色 --- */

/* 疾病管理：左白右暖色 */
.card-illness .card-image-wrapper {
  /* 设置右侧 3/8 区域的背景色，对应参考图中猪那一块的淡黄色/米色 */
  background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
}

/* 药品管理：左白右蓝色 */
/* 注意：现在左侧文字区默认是白色背景（父级 .card 背景），
   我们需要给右侧容器单独加蓝色背景 */
.card-medicine .card-image-wrapper {
  /* 对应参考图中药瓶那一块的蓝色背景 */
  background: linear-gradient(135deg, #8baaf0 0%, #688fd6 100%);
}
/* 药品管理的文字颜色保持深色（因为背景是白色了），或者您可以根据喜好修改 */
.card-medicine h2 {
   color: #3E2723;
}
.card-medicine p {
   color: #8D6E63;
}
.card:hover .card-image {
  transform: scale(1.05) rotate(3deg); /* 悬停时图片微微动态 */
}


.card-illness h2 {
  color: #3E2723; /* 深褐色标题 */
}
.card-illness p {
  color: #8D6E63; /* 浅褐色文字 */
}


/* 右侧卡片：药品管理 (蓝色渐变风格，完全还原设计图) */
.card-medicine {
  /* 蓝色渐变背景 */
  background: linear-gradient(135deg, #7F9FD4 0%, #86B4F0 100%);
  border: none;
}
.card-medicine h2 {
  font-size: 24px;
  margin-bottom: 8px;
  /* 白色文字 */
}
.card-medicine p {
  font-size: 14px;
  line-height: 1.5;
  opacity: 0.9;
}



/* 文章区 */
.article-section {
  width: 85%;
  margin: 60px auto 40px;
}
.article-section h2 {
  text-align: center;
  font-size: 32px;
  /* 暖棕色标题 */
  color: #5D4037;
  margin-bottom: 40px;
  font-weight: 700;
}
.article-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 30px;
}

/* 文章卡片：从深色改为亮色卡片 */
.article-card {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  transition: 0.3s;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
  border: 1px solid #f0f0f0;
}
.article-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(139, 115, 85, 0.15);
}
.article-card img {
  width: 100%;
  height: 180px;
  object-fit: cover;
}
.article-info {
  padding: 20px;
}
.article-info h3 {
  font-size: 18px;
  color: #3e2723;
  margin-bottom: 8px;
  line-height: 1.4;
}
.article-info p {
  color: #795548;
  font-size: 13px;
  margin-bottom: 15px;
  line-height: 1.6;
}
.article-meta {
  display: flex;
  justify-content: space-between;
  color: #a1887f; /* 浅棕色时间文字 */
  font-size: 12px;
  border-top: 1px solid #f5f5f5;
  padding-top: 10px;
}
</style>