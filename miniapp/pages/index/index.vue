<template>
	<view class="layout">
		<!-- 顶部用户信息栏 -->
		<view class="user">
			<view class="left">
				<image src="https://tse4-mm.cn.bing.net.th/id/OIP-C.Xd88RmKtrH3ORAfPnL3gwAAAAA?w=168&h=180&c=7&r=0&o=5&dpr=1.3&pid=1.7" mode="aspectFill"></image>
				<view class="text-wrap">
					<view class="text-main">{{greeting}}，{{userName}}</view>
					<!-- <view class="text-sub">专业猫咪健康管理助手</view> -->
				</view>
			</view>
			<view class="right">
				<view class="icon-wrap" @click="showNotice">
					<uni-icons class="icon icon1" type="notification" size="25" color="#666"></uni-icons>
					<view v-if="showBadge" class="badge"></view>
				</view>
				<view class="icon-wrap" @click="gotoSetting">
					<uni-icons class="icon icon2" type="gear" size="25" color="#666"></uni-icons>
				</view>
			</view>
		</view>
		
		<!-- 主滚动区域 -->
		<scroll-view class="main-scroll" scroll-y="true" :scroll-with-animation="true">
			<!-- 品牌介绍区域 - 优化为视觉焦点 -->
			<view class="brand-section">
				<view class="brand-card">
					<view class="brand-bg">
						<view class="brand-content">
							<view class="brand-title">猫咪健康百科问答系统</view>
							<view class="brand-subtitle">专业的猫咪健康管理平台</view>
							<view class="statistic-wrap">
								<view class="statistic-item">
									<view class="statistic-num">1000+</view>
									<view class="statistic-text">疾病数</view>
								</view>
								<view class="statistic-item">
									<view class="statistic-num">500+</view>
									<view class="statistic-text">药品库</view>
								</view>
								<view class="statistic-item">
									<view class="statistic-num">10000+</view>
									<view class="statistic-text">用户</view>
								</view>
							</view>
						</view>
					</view>
					<!-- 装饰元素 -->
					<view class="decoration-item deco-1"></view>
					<view class="decoration-item deco-2"></view>
					<view class="decoration-item deco-3"></view>
				</view>
			</view>
			
			<!-- 核心功能模块 - 优化为卡片式 -->
			<view class="function-section">
				<view class="section-header">
					<view class="section-title-line">
						<view class="section-dot"></view>
						<text class="section-title">核心功能</text>
					</view>
					<view class="section-subtitle">全面守护猫咪健康</view>
				</view>
				
				<view class="function-grid">
					<view class="function-card" @click="gotoDoctor">
						<view class="card-header">
							<view class="card-icon-wrap">
								<image src="/static/images/item-doctor.png" mode="aspectFill"></image>
							</view>
							<view class="card-tag">智能</view>
						</view>
						<view class="card-content">
							<view class="card-title">AI兽医</view>
							<view class="card-desc">智能诊断，快速准确</view>
						</view>
						<view class="card-footer">
							<view class="card-hint">立即体验</view>
							<uni-icons type="arrowright" size="16" color="#4A6FA5"></uni-icons>
						</view>
					</view>
					
					<view class="function-card" @click="gotoIllness">
						<view class="card-header">
							<view class="card-icon-wrap">
								<image src="/static/images/search-h.png" mode="aspectFill"></image>
							</view>
							<view class="card-tag">查询</view>
						</view>
						<view class="card-content">
							<view class="card-title">疾病查询</view>
							<view class="card-desc">疾病信息，症状诊断</view>
						</view>
						<view class="card-footer">
							<view class="card-hint">去查询</view>
							<uni-icons type="arrowright" size="16" color="#4A6FA5"></uni-icons>
						</view>
					</view>
					
					<view class="function-card" @click="gotoMedecine">
						<view class="card-header">
							<view class="card-icon-wrap">
								<image src="/static/images/item-medicine.png" mode="aspectFill"></image>
							</view>
							<view class="card-tag">管理</view>
						</view>
						<view class="card-content">
							<view class="card-title">药品管理</view>
							<view class="card-desc">用药指导，安全用药</view>
						</view>
						<view class="card-footer">
							<view class="card-hint">去管理</view>
							<uni-icons type="arrowright" size="16" color="#4A6FA5"></uni-icons>
						</view>
					</view>
					
					<view class="function-card" @click="gotoKnowledge">
						<view class="card-header">
							<view class="card-icon-wrap">
								<image src="/static/images/item-book.png" mode="aspectFill"></image>
							</view>
							<view class="card-tag">学习</view>
						</view>
						<view class="card-content">
							<view class="card-title">知识库</view>
							<view class="card-desc">养殖知识，最新资讯</view>
						</view>
						<view class="card-footer">
							<view class="card-hint">去学习</view>
							<uni-icons type="arrowright" size="16" color="#4A6FA5"></uni-icons>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 引导区域 - 代替最近活动 -->
			<view class="guide-section">
				<view class="section-header">
					<view class="section-title-line">
						<view class="section-dot"></view>
						<text class="section-title">开始使用</text>
					</view>
					<view class="section-subtitle">选择您需要的服务</view>
				</view>
				
				<view class="guide-grid">
					<view class="guide-item" @click="gotoDoctor">
						<view class="guide-icon">
							<image src="/static/images/item-doctor.png" mode="aspectFill"></image>
						</view>
						<view class="guide-content">
							<view class="guide-title">需要诊断？</view>
							<view class="guide-text">AI兽医帮您快速分析</view>
						</view>
					</view>
					
					<view class="guide-item" @click="gotoIllness">
						<view class="guide-icon">
							<image src="/static/images/search-h.png" mode="aspectFill"></image>
						</view>
						<view class="guide-content">
							<view class="guide-title">查询疾病？</view>
							<view class="guide-text">专业疾病数据库</view>
						</view>
					</view>
					
					<view class="guide-item" @click="gotoKnowledge">
						<view class="guide-icon">
							<image src="/static/images/item-book.png" mode="aspectFill"></image>
						</view>
						<view class="guide-content">
							<view class="guide-title">学习知识？</view>
							<view class="guide-text">猫咪健康知识库</view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 平台特色区域 -->
			<view class="feature-section">
				<view class="section-header">
					<view class="section-title-line">
						<view class="section-dot"></view>
						<text class="section-title">平台特色</text>
					</view>
				</view>
				
				<view class="feature-list">
					<view class="feature-item">
						<view class="feature-icon">✓</view>
						<view class="feature-content">
							<view class="feature-title">专业权威</view>
							<view class="feature-text">基于兽医专业知识的AI诊断系统</view>
						</view>
					</view>
					
					<view class="feature-item">
						<view class="feature-icon">✓</view>
						<view class="feature-content">
							<view class="feature-title">全面覆盖</view>
							<view class="feature-text">涵盖1000+猫咪疾病和500+药品</view>
						</view>
					</view>
					
					<view class="feature-item">
						<view class="feature-icon">✓</view>
						<view class="feature-content">
							<view class="feature-title">便捷易用</view>
							<view class="feature-text">随时随地，快速获取健康管理服务</view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 底部提示 -->
			<view class="footer-tip">
				<view class="tip-icon">🐱</view>
				<view class="tip-text">关爱猫咪健康，从专业管理开始</view>
			</view>
			
			<!-- 底部留白 -->
			<view class="bottom-space"></view>
		</scroll-view>
		
		<!-- #ifdef H5 -->
		<TabBar />
		<!-- #endif -->
	</view>
</template>

<script setup>
import TabBar from '@/components/TabBar.vue'
import { ref, computed,onMounted } from 'vue';
import { getUserInfo } from '../../api/user.js'
import { userInfo } from 'os';

const userName = ref(''); // 初始值为空
onMounted(async()=>{
	// 控制台打印严格模式状态
	  console.log('Vue 严格模式是否开启：', __VUE_STRICT_MODE__)
	
 	const userId = uni.getStorageSync('userId')
	const res = await getUserInfo(userId)
	if (res?.data) {
	// console.log("==============",res.data)
	 userName.value = res.data.userName; // 赋值给响应式变量
	 uni.setStorageSync('userName', res.data.userName)
	uni.setStorageSync('userAge', res.data.userAge)
	uni.setStorageSync('userSex', res.data.userSex)
	uni.setStorageSync('userEmail', res.data.userEmail)
	uni.setStorageSync('userTel', res.data.userTel)
	uni.setStorageSync('userImgPath', res.data.imgPath)
	}
	
})



// 是否显示角标
const showBadge = ref(true);

// 计算问候语
const greeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 6) return '夜深了';
  if (hour < 12) return '早上好';
  if (hour < 14) return '中午好';
  if (hour < 18) return '下午好';
  return '晚上好';
});

// 原有功能函数保持不变
const gotoDoctor = () => {
	uni.switchTab({
		url:"/pages/AIDoctor/AIDoctor"
	})
}

const gotoIllness = () => {
	uni.switchTab({
		url:"/pages/SearchIllness/SearchIllness"
	})
}

const gotoKnowledge = () => {
	uni.switchTab({
		url:"/pages/Knowledge/Knowledge"
	})
}

const gotoMedecine = () => {
	uni.navigateTo({
		url:"/pages/medicine/medicine"
	})
}

const showNotice = () => {
	uni.showToast({
		title: '暂无新通知',
		icon: 'none'
	})
	showBadge.value = false;
}

const gotoSetting = () => {
	uni.showToast({
		title: '设置页面开发中',
		icon: 'none'
	})
}
</script>

<style lang="scss" scoped>
.layout {
	height: 100vh;
	width: 100%;
	box-sizing: border-box;
	background: linear-gradient(180deg, #F8FAFC 0%, #F1F5F9 100%);
	overflow: hidden;
	
	// 用户信息栏优化
	.user {
		display: flex;
		padding: 20rpx 30rpx;
		justify-content: space-between;
		align-items: center;
		background-color: rgba(255, 255, 255, 0.98);
		backdrop-filter: blur(10px);
		box-shadow: 0 4rpx 20rpx rgba(42, 67, 101, 0.08);
		box-sizing: border-box;
		width: 100%;
		position: relative;
		z-index: 10;
		
		.left {
			display: flex;
			align-items: center;
			
			image {
				width: 88rpx;
				height: 88rpx;
				border-radius: 50%;
				box-shadow: 0 4rpx 12rpx rgba(42, 67, 101, 0.15);
				border: 2rpx solid rgba(255, 255, 255, 0.9);
			}
			
			.text-wrap {
				margin-left: 24rpx;
				
				.text-main {
					font-size: 34rpx;
					font-weight: 700;
					color: #2A4365;
					line-height: 1.3;
					margin-bottom: 6rpx;
				}
				
				.text-sub {
					font-size: 24rpx;
					color: #718096;
					line-height: 1.2;
					font-weight: 500;
				}
			}
		}
		
		.right {
			display: flex;
			
			.icon-wrap {
				width: 64rpx;
				height: 64rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				border-radius: 16rpx;
				background: linear-gradient(135deg, #EDF2F7, #E2E8F0);
				position: relative;
				transition: all 0.3s ease;
				
				&:first-child {
					margin-right: 20rpx;
				}
				
				&:active {
					transform: scale(0.95);
					background: linear-gradient(135deg, #E2E8F0, #CBD5E0);
				}
				
				.badge {
					position: absolute;
					top: 8rpx;
					right: 8rpx;
					width: 12rpx;
					height: 12rpx;
					background: #E53E3E;
					border-radius: 50%;
					border: 2rpx solid white;
				}
			}
		}
	}
	
	// 主滚动区域
	.main-scroll {
		height: calc(100vh - 120rpx);
		padding: 0 30rpx;
		box-sizing: border-box;
		width: 100%;
	}
	
	// 品牌区域优化 - 改为医疗蓝配色
	.brand-section {
		margin-top: 20rpx;
		
		.brand-card {
			position: relative;
			border-radius: 24rpx;
			overflow: hidden;
			box-shadow: 0 8rpx 30rpx rgba(66, 153, 225, 0.2);
			
			.brand-bg {
				background: linear-gradient(135deg, #4A6FA5, #38B2AC, #4299E1);
				padding: 40rpx 30rpx;
				position: relative;
				z-index: 1;
			}
			
			.brand-content {
				position: relative;
				z-index: 2;
				
				.brand-title {
					font-size: 36rpx;
					font-weight: 800;
					color: #fff;
					line-height: 1.3;
					margin-bottom: 12rpx;
					text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
				}
				
				.brand-subtitle {
					font-size: 26rpx;
					color: rgba(255, 255, 255, 0.95);
					margin-bottom: 40rpx;
					font-weight: 500;
				}
				
				.statistic-wrap {
					display: flex;
					justify-content: space-around;
					
					.statistic-item {
						text-align: center;
						
						.statistic-num {
							font-size: 42rpx;
							font-weight: 900;
							color: #fff;
							line-height: 1;
							margin-bottom: 8rpx;
							text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
						}
						
						.statistic-text {
							font-size: 22rpx;
							color: rgba(255, 255, 255, 0.9);
							font-weight: 500;
						}
					}
				}
			}
			
			// 装饰元素
			.decoration-item {
				position: absolute;
				border-radius: 50%;
				background: rgba(255, 255, 255, 0.15);
				z-index: 1;
			}
			
			.deco-1 {
				width: 120rpx;
				height: 120rpx;
				top: -40rpx;
				right: -40rpx;
			}
			
			.deco-2 {
				width: 80rpx;
				height: 80rpx;
				bottom: 20rpx;
				left: 20rpx;
			}
			
			.deco-3 {
				width: 60rpx;
				height: 60rpx;
				bottom: 60rpx;
				right: 60rpx;
			}
		}
	}
	
	// 所有section-header统一样式
	.section-header {
		margin-bottom: 30rpx;
		
		.section-title-line {
			display: flex;
			align-items: center;
			margin-bottom: 12rpx;
			
			.section-dot {
				width: 12rpx;
				height: 12rpx;
				background: linear-gradient(135deg, #4A6FA5, #38B2AC);
				border-radius: 50%;
				margin-right: 12rpx;
			}
			
			.section-title {
				font-size: 32rpx;
				font-weight: 700;
				color: #2A4365;
			}
		}
		
		// 修复：添加section-subtitle的样式
		.section-subtitle {
			font-size: 26rpx;
			color: #718096;
			padding-left: 24rpx;
		}
	}
	
	// 功能区域
	.function-section {
		margin-top: 40rpx;
		
		.function-grid {
			display: grid;
			grid-template-columns: repeat(2, 1fr);
			gap: 24rpx;
			
			.function-card {
				background: rgba(255, 255, 255, 0.95);
				backdrop-filter: blur(10px);
				border-radius: 20rpx;
				padding: 30rpx;
				box-shadow: 0 4rpx 16rpx rgba(66, 153, 225, 0.1);
				border: 1rpx solid rgba(226, 232, 240, 0.6);
				transition: all 0.3s ease;
				
				&:active {
					transform: translateY(4rpx);
					box-shadow: 0 2rpx 8rpx rgba(66, 153, 225, 0.1);
				}
				
				.card-header {
					display: flex;
					justify-content: space-between;
					align-items: flex-start;
					margin-bottom: 25rpx;
					
					.card-icon-wrap {
						width: 70rpx;
						height: 70rpx;
						border-radius: 18rpx;
						background: linear-gradient(135deg, #EBF8FF, #BEE3F8);
						display: flex;
						align-items: center;
						justify-content: center;
						
						image {
							width: 36rpx;
							height: 36rpx;
						}
					}
					
					.card-tag {
						font-size: 20rpx;
						color: #4A6FA5;
						background: rgba(66, 153, 225, 0.1);
						padding: 4rpx 12rpx;
						border-radius: 12rpx;
					}
				}
				
				.card-content {
					margin-bottom: 25rpx;
					
					.card-title {
						font-size: 30rpx;
						font-weight: 700;
						color: #2A4365;
						margin-bottom: 8rpx;
					}
					
					.card-desc {
						font-size: 24rpx;
						color: #718096;
					}
				}
				
				.card-footer {
					display: flex;
					align-items: center;
					justify-content: space-between;
					border-top: 1rpx solid rgba(226, 232, 240, 0.6);
					padding-top: 20rpx;
					
					.card-hint {
						font-size: 24rpx;
						color: #4A6FA5;
						font-weight: 500;
					}
				}
			}
		}
	}
	
	// 引导区域
	.guide-section {
		margin-top: 40rpx;
		
		.guide-grid {
			display: grid;
			grid-template-columns: repeat(3, 1fr);
			gap: 20rpx;
			
			.guide-item {
				background: rgba(255, 255, 255, 0.95);
				border-radius: 18rpx;
				padding: 25rpx;
				display: flex;
				flex-direction: column;
				align-items: center;
				box-shadow: 0 4rpx 16rpx rgba(66, 153, 225, 0.1);
				transition: all 0.3s ease;
				border: 1rpx solid rgba(226, 232, 240, 0.6);
				
				&:active {
					transform: translateY(4rpx);
					background: rgba(255, 255, 255, 1);
				}
				
				.guide-icon {
					width: 60rpx;
					height: 60rpx;
					border-radius: 15rpx;
					background: linear-gradient(135deg, #EDF2F7, #E2E8F0);
					display: flex;
					align-items: center;
					justify-content: center;
					margin-bottom: 20rpx;
					
					image {
						width: 30rpx;
						height: 30rpx;
					}
				}
				
				.guide-content {
					text-align: center;
					
					.guide-title {
						font-size: 26rpx;
						font-weight: 700;
						color: #2A4365;
						margin-bottom: 6rpx;
					}
					
					.guide-text {
						font-size: 22rpx;
						color: #718096;
					}
				}
			}
		}
	}
	
	// 平台特色区域
	.feature-section {
		margin-top: 40rpx;
		
		.feature-list {
			background: rgba(255, 255, 255, 0.95);
			border-radius: 20rpx;
			padding: 30rpx;
			box-shadow: 0 4rpx 16rpx rgba(66, 153, 225, 0.1);
			border: 1rpx solid rgba(226, 232, 240, 0.6);
			
			.feature-item {
				display: flex;
				align-items: flex-start;
				margin-bottom: 30rpx;
				
				&:last-child {
					margin-bottom: 0;
				}
				
				.feature-icon {
					width: 40rpx;
					height: 40rpx;
					background: linear-gradient(135deg, #4A6FA5, #38B2AC);
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					color: white;
					font-weight: bold;
					margin-right: 20rpx;
					flex-shrink: 0;
				}
				
				.feature-content {
					flex: 1;
					
					.feature-title {
						font-size: 28rpx;
						font-weight: 700;
						color: #2A4365;
						margin-bottom: 8rpx;
					}
					
					.feature-text {
						font-size: 24rpx;
						color: #718096;
						line-height: 1.4;
					}
				}
			}
		}
	}
	
	// 底部提示
	.footer-tip {
		margin: 40rpx 0 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(135deg, rgba(66, 153, 225, 0.1), rgba(56, 178, 172, 0.1));
		border-radius: 50rpx;
		padding: 25rpx;
		
		.tip-icon {
			font-size: 36rpx;
			margin-right: 15rpx;
		}
		
		.tip-text {
			font-size: 26rpx;
			color: #2A4365;
			font-weight: 500;
		}
	}
	
	.bottom-space {
		height: 40rpx;
	}
}

// 适配深色模式
@media (prefers-color-scheme: dark) {
	.layout {
		background: linear-gradient(180deg, #1A202C 0%, #171923 100%);
		
		.user {
			background-color: rgba(45, 55, 72, 0.95);
			
			.text-main {
				color: #CBD5E0;
			}
			
			.text-sub {
				color: #A0AEC0;
			}
			
			.icon-wrap {
				background: linear-gradient(135deg, #2D3748, #4A5568);
			}
		}
		
		.function-card, .guide-item, .feature-list {
			background-color: rgba(45, 55, 72, 0.8);
			border-color: rgba(74, 85, 104, 0.4);
			
			.card-title, .guide-title, .feature-title {
				color: #CBD5E0;
			}
			
			.card-desc, .guide-text, .feature-text {
				color: #A0AEC0;
			}
			
			.card-icon-wrap {
				background: linear-gradient(135deg, #2D3748, #4A5568) !important;
			}
			
			.guide-icon {
				background: linear-gradient(135deg, #2D3748, #4A5568) !important;
			}
		}
		
		.footer-tip {
			background: linear-gradient(135deg, rgba(66, 153, 225, 0.2), rgba(56, 178, 172, 0.2));
			
			.tip-text {
				color: #CBD5E0;
			}
		}
		
		.section-title {
			color: #CBD5E0 !important;
		}
		
		.section-subtitle {
			color: #A0AEC0 !important;
		}
		
		.section-dot {
			background: linear-gradient(135deg, #4299E1, #38B2AC) !important;
		}
		
		.brand-bg {
			background: linear-gradient(135deg, #2B6CB0, #319795, #3182CE) !important;
		}
	}
}

// 小程序特殊适配
// #ifdef MP-WEIXIN
.layout {
	.user {
		padding: 20rpx 24rpx;
	}
	.main-scroll {
		padding: 0 24rpx;
	}
}
// #endif
</style>