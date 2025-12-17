<template>
	<view class="layout">
		<view class="bg-circle circle-1"></view>
		<view class="bg-circle circle-2"></view>

		<view class="user">
			<view class="left">
				<view class="avatar-box">
					<image :src="userImgPath || '/static/images/default-avatar.png'" mode="aspectFill"></image>
				</view>
				<view class="text-wrap">
					<view class="text-main">
						{{greeting}}，{{userName || '铲屎官'}}
						<text class="emoji">🐾</text>
					</view>
					<view class="text-sub">今天也要好好照顾主子哦~</view>
				</view>
			</view>
			</view>
		
		<scroll-view class="main-scroll" scroll-y="true" :scroll-with-animation="true">
			
			<view class="brand-section">
				<view class="brand-card">
					<view class="brand-bg">
						<view class="brand-content">
							<view class="brand-header">
								<view>
									<view class="brand-title">猫咪健康百科</view>
									<view class="brand-subtitle">科学养宠 · 贴心守护</view>
								</view>
								<view class="brand-icon">🐱</view>
							</view>
							
							<view class="statistic-wrap">
								<view class="statistic-item">
									<view class="statistic-num">1000+</view>
									<view class="statistic-text">常见病库</view>
								</view>
								<view class="line"></view>
								<view class="statistic-item">
									<view class="statistic-num">500+</view>
									<view class="statistic-text">药品百科</view>
								</view>
								<view class="line"></view>
								<view class="statistic-item">
									<view class="statistic-num">1W+</view>
									<view class="statistic-text">猫友信赖</view>
								</view>
							</view>
						</view>
					</view>
					<view class="bubble b-1"></view>
					<view class="bubble b-2"></view>
				</view>
			</view>
			
			<view class="function-section">
				<view class="section-header">
					<view class="section-title-line">
						<view class="paw-icon">🐾</view>
						<text class="section-title">核心功能</text>
					</view>
					<view class="section-subtitle">全方位守护主子健康</view>
				</view>
				
				<view class="function-grid">
					<view class="function-card card-pink" @click="gotoDoctor">
						<view class="card-icon-wrap icon-bg-pink">
							<image src="/static/images/item-doctor.png" mode="aspectFill"></image>
						</view>
						<view class="card-info">
							<view class="card-title">AI兽医</view>
							<view class="card-desc">智能诊断病情</view>
						</view>
						<view class="go-btn">Go</view>
					</view>
					
					<view class="function-card card-blue" @click="gotoIllness">
						<view class="card-icon-wrap icon-bg-blue">
							<image src="/static/images/search-h.png" mode="aspectFill"></image>
						</view>
						<view class="card-info">
							<view class="card-title">疾病查询</view>
							<view class="card-desc">查症状找原因</view>
						</view>
						<view class="go-btn">Go</view>
					</view>
					
					<view class="function-card card-green" @click="gotoMedecine">
						<view class="card-icon-wrap icon-bg-green">
							<image src="/static/images/item-medicine.png" mode="aspectFill"></image>
						</view>
						<view class="card-info">
							<view class="card-title">药品管理</view>
							<view class="card-desc">安全用药指南</view>
						</view>
						<view class="go-btn">Go</view>
					</view>
					
					<view class="function-card card-orange" @click="gotoKnowledge">
						<view class="card-icon-wrap icon-bg-orange">
							<image src="/static/images/item-book.png" mode="aspectFill"></image>
						</view>
						<view class="card-info">
							<view class="card-title">喵星知识</view>
							<view class="card-desc">新手养猫必读</view>
						</view>
						<view class="go-btn">Go</view>
					</view>
				</view>
			</view>
			
			<view class="guide-section">
				<view class="section-header">
					<view class="section-title-line">
						<view class="paw-icon">🐾</view>
						<text class="section-title">快速指引</text>
					</view>
				</view>
				
				<scroll-view scroll-x class="guide-scroll" :show-scrollbar="false">
					<view class="guide-item" @click="gotoDoctor">
						<view class="guide-tag">急</view>
						<text>主子不舒服？</text>
						<image class="guide-mini-img" src="/static/images/item-doctor.png"></image>
					</view>
					<view class="guide-item" @click="gotoKnowledge">
						<view class="guide-tag tag-blue">学</view>
						<text>猫语翻译官</text>
						<image class="guide-mini-img" src="/static/images/item-book.png"></image>
					</view>
					<view class="guide-item" @click="gotoIllness">
						<view class="guide-tag tag-green">查</view>
						<text>疫苗时间表</text>
						<image class="guide-mini-img" src="/static/images/search-h.png"></image>
					</view>
				</scroll-view>
			</view>
			
			<view class="feature-section">
				<view class="section-header">
					<view class="section-title-line">
						<view class="paw-icon">🐾</view>
						<text class="section-title">平台特色</text>
					</view>
				</view>
				
				<view class="feature-card">
					<view class="feature-row">
						<view class="f-icon">🏆</view>
						<view class="f-text">
							<view class="f-title">专业权威</view>
							<view class="f-desc">基于兽医专业知识构建</view>
						</view>
					</view>
					<view class="divider"></view>
					<view class="feature-row">
						<view class="f-icon">📚</view>
						<view class="f-text">
							<view class="f-title">全面覆盖</view>
							<view class="f-desc">收录1000+种猫咪病症</view>
						</view>
					</view>
				</view>
			</view>
			
			<view class="footer-tip">
				<text>— 🐱 每一个生命都值得被温柔以待 🐱 —</text>
			</view>
			
			<view class="bottom-space"></view>
		</scroll-view>
		
		
		</view>
</template>

<script setup>
import TabBar from '@/components/TabBar.vue'
import { ref, computed, onMounted } from 'vue';
import { getUserInfo } from '../../api/user.js'

const userName = ref('');
const userImgPath = ref('');

onMounted(async()=>{
	// 保持原有的逻辑不变
	console.log('Vue 严格模式是否开启：', __VUE_STRICT_MODE__)
	const userId = uni.getStorageSync('userId')
	const res = await getUserInfo(userId)
	if (res?.data) {
		userName.value = res.data.userName;
		userImgPath.value = res.data.imgPath
		uni.setStorageSync('userName', res.data.userName)
		uni.setStorageSync('userAge', res.data.userAge)
		uni.setStorageSync('userSex', res.data.userSex)
		uni.setStorageSync('userEmail', res.data.userEmail)
		uni.setStorageSync('userTel', res.data.userTel)
		uni.setStorageSync('userImgPath', res.data.imgPath)
	}
})

// 计算问候语
const greeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 6) return '夜深了';
  if (hour < 12) return '早安喵'; // 改可爱一点
  if (hour < 14) return '午安喵';
  if (hour < 18) return '下午好';
  return '晚安喵';
});

// 路由跳转保持不变
const gotoDoctor = () => uni.switchTab({ url:"/pages/AIDoctor/AIDoctor" })
const gotoIllness = () => uni.switchTab({ url:"/pages/SearchIllness/SearchIllness" })
const gotoKnowledge = () => uni.switchTab({ url:"/pages/Knowledge/Knowledge" })
const gotoMedecine = () => uni.navigateTo({ url:"/pages/medicine/medicine" })

</script>

<style lang="scss" scoped>
/* 变量定义：保持与登录页一致的暖色调 */
$primary-pink: #ff9a9e;
$primary-gradient: linear-gradient(120deg, #ff9a9e 0%, #fecfef 100%);
$bg-gradient: linear-gradient(180deg, #fff1eb 0%, #ace0f9 100%);
$card-bg: rgba(255, 255, 255, 0.9);
$text-main: #444;
$text-sub: #888;

.layout {
	height: 100vh;
	width: 100%;
	box-sizing: border-box;
	background: $bg-gradient; /* 统一登录页背景 */
	overflow: hidden;
	position: relative;
	
	/* 顶部装饰圆 - 增加氛围感 */
	.bg-circle {
		position: absolute;
		border-radius: 50%;
		z-index: 1;
		filter: blur(60rpx);
		opacity: 0.6;
	}
	.circle-1 {
		width: 300rpx;
		height: 300rpx;
		background: #fecfef;
		top: -100rpx;
		right: -50rpx;
	}
	.circle-2 {
		width: 200rpx;
		height: 200rpx;
		background: #ace0f9;
		top: 100rpx;
		left: -60rpx;
	}
	
	// 用户栏
	.user {
		padding: 20rpx 40rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		position: relative;
		z-index: 10;
		/* 移除明显的白色背景，改为透明+稍微下移，更通透 */
		margin-top: 10rpx;
		
		.left {
			display: flex;
			align-items: center;
			
			.avatar-box {
				padding: 6rpx;
				background: #fff;
				border-radius: 50%;
				box-shadow: 0 4rpx 15rpx rgba(255, 154, 158, 0.3);
				
				image {
					width: 90rpx;
					height: 90rpx;
					border-radius: 50%;
					display: block;
				}
			}
			
			.text-wrap {
				margin-left: 24rpx;
				
				.text-main {
					font-size: 36rpx;
					font-weight: 700;
					color: $text-main;
					display: flex;
					align-items: center;
					.emoji { margin-left: 10rpx; font-size: 30rpx; }
				}
				
				.text-sub {
					font-size: 24rpx;
					color: $text-sub;
					margin-top: 6rpx;
				}
			}
		}
	}
	
	// 主滚动区
	.main-scroll {
		height: calc(100vh - 140rpx);
		padding: 0 30rpx;
		box-sizing: border-box;
		position: relative;
		z-index: 2;
	}
	
	// 品牌/数据卡片 - 视觉重心
	.brand-section {
		margin-top: 20rpx;
		margin-bottom: 40rpx;
		
		.brand-card {
			position: relative;
			border-radius: 40rpx; /* 大圆角 */
			overflow: hidden;
			box-shadow: 0 15rpx 35rpx rgba(255, 154, 158, 0.3);
			transform: translateZ(0); /* 开启硬件加速防止圆角溢出 */
			
			.brand-bg {
				background: linear-gradient(110deg, #ff9a9e, #fad0c4);
				padding: 40rpx;
				position: relative;
				z-index: 2;
			}
			
			.brand-header {
				display: flex;
				justify-content: space-between;
				align-items: flex-start;
				margin-bottom: 40rpx;
				
				.brand-title {
					font-size: 38rpx;
					font-weight: 800;
					color: #fff;
					letter-spacing: 2rpx;
				}
				.brand-subtitle {
					font-size: 24rpx;
					color: rgba(255,255,255, 0.9);
					margin-top: 8rpx;
				}
				.brand-icon {
					font-size: 60rpx;
					opacity: 0.8;
					transform: rotate(15deg);
				}
			}

			.statistic-wrap {
				display: flex;
				justify-content: space-between;
				align-items: center;
				background: rgba(255,255,255,0.15);
				border-radius: 24rpx;
				padding: 20rpx 10rpx;
				backdrop-filter: blur(5px);
				
				.line {
					width: 2rpx;
					height: 30rpx;
					background: rgba(255,255,255,0.4);
				}
				
				.statistic-item {
					text-align: center;
					flex: 1;
					
					.statistic-num {
						font-size: 36rpx;
						font-weight: 700;
						color: #fff;
						margin-bottom: 4rpx;
					}
					
					.statistic-text {
						font-size: 22rpx;
						color: rgba(255, 255, 255, 0.95);
					}
				}
			}
			
			/* 卡片内的装饰气泡 */
			.bubble {
				position: absolute;
				border-radius: 50%;
				background: rgba(255,255,255,0.2);
				z-index: 1;
			}
			.b-1 { width: 150rpx; height: 150rpx; top: -50rpx; right: -30rpx; }
			.b-2 { width: 80rpx; height: 80rpx; bottom: 30rpx; left: 20rpx; }
		}
	}
	
	// 通用标题样式
	.section-header {
		margin-bottom: 24rpx;
		display: flex;
		align-items: baseline;
		justify-content: space-between;
		padding: 0 10rpx;
		
		.section-title-line {
			display: flex;
			align-items: center;
			
			.paw-icon {
				font-size: 28rpx;
				margin-right: 12rpx;
				/* 旋转一点点，更俏皮 */
				transform: rotate(20deg); 
			}
			
			.section-title {
				font-size: 34rpx;
				font-weight: 700;
				color: $text-main;
			}
		}
		
		.section-subtitle {
			font-size: 24rpx;
			color: #999;
		}
	}
	
	// 功能Grid - 糖果色风格
	.function-section {
		margin-bottom: 40rpx;
		
		.function-grid {
			display: grid;
			grid-template-columns: repeat(2, 1fr);
			gap: 24rpx;
			
			.function-card {
				background: #fff;
				border-radius: 32rpx;
				padding: 30rpx;
				box-shadow: 0 8rpx 20rpx rgba(0,0,0,0.03);
				display: flex;
				flex-direction: column;
				position: relative;
				transition: all 0.2s;
				border: 2rpx solid transparent;
				
				&:active {
					transform: scale(0.98);
				}
				
				/* 顶部图标区域 */
				.card-icon-wrap {
					width: 80rpx;
					height: 80rpx;
					border-radius: 24rpx;
					display: flex;
					align-items: center;
					justify-content: center;
					margin-bottom: 24rpx;
					
					image { width: 44rpx; height: 44rpx; }
				}
				
				.card-title {
					font-size: 30rpx;
					font-weight: 700;
					color: #333;
					margin-bottom: 8rpx;
				}
				
				.card-desc {
					font-size: 22rpx;
					color: #999;
					margin-bottom: 20rpx;
				}
				
				.go-btn {
					width: 60rpx;
					height: 36rpx;
					line-height: 36rpx;
					text-align: center;
					background: #f5f5f5;
					border-radius: 18rpx;
					font-size: 20rpx;
					color: #999;
					align-self: flex-start;
				}
				
				/* 配色方案 */
				&.card-pink { 
					.icon-bg-pink { background: #fff0f0; }
					&:hover { border-color: #ffcccc; }
				}
				&.card-blue { 
					.icon-bg-blue { background: #e8f4ff; }
					&:hover { border-color: #cceeff; }
				}
				&.card-green { 
					.icon-bg-green { background: #eaffea; }
					&:hover { border-color: #ccffcc; }
				}
				&.card-orange { 
					.icon-bg-orange { background: #fff8e1; }
					&:hover { border-color: #ffecc2; }
				}
			}
		}
	}
	
	// 横向滚动引导
	.guide-section {
		margin-bottom: 40rpx;
		
		.guide-scroll {
			white-space: nowrap;
			width: 100%;
			
			.guide-item {
				display: inline-flex;
				align-items: center;
				background: #fff;
				padding: 20rpx 30rpx;
				border-radius: 50rpx; /* 胶囊形状 */
				margin-right: 20rpx;
				box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.03);
				
				.guide-tag {
					background: #ff9a9e;
					color: #fff;
					font-size: 20rpx;
					padding: 4rpx 10rpx;
					border-radius: 10rpx;
					margin-right: 14rpx;
					
					&.tag-blue { background: #a18cd1; }
					&.tag-green { background: #84fab0; color: #444;}
				}
				
				text {
					font-size: 26rpx;
					color: #555;
					font-weight: 600;
					margin-right: 14rpx;
				}
				
				.guide-mini-img {
					width: 30rpx;
					height: 30rpx;
					opacity: 0.8;
				}
			}
		}
	}
	
	// 平台特色
	.feature-section {
		.feature-card {
			background: #fff;
			border-radius: 30rpx;
			padding: 30rpx;
			box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.02);
			
			.divider {
				height: 2rpx;
				background: #f5f5f5;
				margin: 20rpx 0;
			}
			
			.feature-row {
				display: flex;
				align-items: center;
				
				.f-icon {
					font-size: 36rpx;
					margin-right: 24rpx;
				}
				
				.f-title {
					font-size: 28rpx;
					font-weight: 700;
					color: #333;
				}
				
				.f-desc {
					font-size: 22rpx;
					color: #999;
					margin-top: 4rpx;
				}
			}
		}
	}
	
	// 底部
	.footer-tip {
		text-align: center;
		padding: 40rpx 0;
		text {
			font-size: 22rpx;
			color: #bbb;
			letter-spacing: 2rpx;
		}
	}
	
	.bottom-space {
		height: 0rpx; /* 留给Tabbar的空间 */
	}
}

/* 深色模式适配 - 保持温暖的深色调 */
@media (prefers-color-scheme: dark) {
	.layout {
		background: linear-gradient(180deg, #1a1a1a 0%, #2c2c2c 100%);
		
		.user .left .text-wrap .text-main { color: #eee; }
		
		.function-card, .guide-item, .feature-card {
			background: #2a2a2a !important;
			
			.card-title, .f-title { color: #eee !important; }
			.card-desc, .f-desc { color: #888 !important; }
			
			/* 深色模式下的图标背景稍微暗一点 */
			.icon-bg-pink { background: rgba(255, 154, 158, 0.1) !important; }
			.icon-bg-blue { background: rgba(66, 153, 225, 0.1) !important; }
			.icon-bg-green { background: rgba(72, 187, 120, 0.1) !important; }
			.icon-bg-orange { background: rgba(237, 137, 54, 0.1) !important; }
			
			.go-btn { background: #333 !important; color: #666 !important; }
		}
		
		.brand-card {
			/* 深色模式下品牌卡片可以稍微暗一点，但保持彩色 */
			.brand-bg {
				background: linear-gradient(110deg, #d66d75, #e29587); 
			}
		}
		
		.section-title { color: #ddd !important; }
	}
}
</style>