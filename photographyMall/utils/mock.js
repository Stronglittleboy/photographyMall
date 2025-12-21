// mock.js - 模拟数据
const mockData = {
  // 店铺信息
  shopInfo: {
    name: "蔓莎公主摄影",
    tags: ["婚纱摄影", "写真摄影", "儿童摄影", "证件照", "全家福摄影"],
    address: "上海市松江区庙前街125号2楼（楼梯口上二楼）",
    guide: "地铁9号线松江大学城站，转公交至庙前街站",
    parking: "门口有停车位",
    coordinates: {
      latitude: 31.0342,
      longitude: 121.2267
    },
    notice: "本店即日起，营业时间改为早9点到晚6点下班",
    businessHours: "9:00-18:00",
    images: [
      "/img/微信图片_20251218140937_180_1433.jpg",
      "/img/微信图片_20251218140938_181_1433.jpg", 
      "/img/微信图片_20251218140939_182_1433.jpg",
      "/img/微信图片_20251218140940_184_1433.jpg"
    ]
  },

  // 优惠折扣
  discounts: [
    {
      id: "1",
      title: "经典四套主题婚纱摄影",
      description: "拍摄尽早预约档期，并制定拍摄...",
      originalPrice: 19600,
      discountPrice: 4988,
      discountRate: "2.54折",
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140941_185_1433.jpg"
    },
    {
      id: "2", 
      title: "肖像形象摄影",
      description: "拍摄前沟通拍摄要求，提前阐述...",
      originalPrice: 800,
      discountPrice: 300,
      discountRate: "3.75折",
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140942_186_1433.jpg"
    },
    {
      id: "3",
      title: "通用证件快照", 
      description: "拍摄尽早预约，提出拍摄要求",
      originalPrice: 150,
      discountPrice: 40,
      discountRate: "2.67折",
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140943_187_1433.jpg"
    },
    {
      id: "4",
      title: "单张形象照拍摄", 
      description: "拍摄时提前与本店说明拍摄要求",
      originalPrice: 200,
      discountPrice: 100,
      discountRate: "5折",
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140944_188_1433.jpg"
    }
  ],

  // 商品分类
  categories: [
    {
      id: "1",
      name: "经典婚纱摄影",
      price: "¥4,999",
      image: "/img/微信图片_20251218140947_189_1433.jpg"
    },
    {
      id: "2", 
      name: "开年经典婚纱摄影套系之二",
      price: "¥3,988",
      image: "/img/微信图片_20251218140949_190_1433.jpg"
    },
    {
      id: "3",
      name: "特价婚纱摄影",
      price: "¥2,988", 
      image: "/img/微信图片_20251218140952_192_1433.jpg"
    },
    {
      id: "4",
      name: "个性写真",
      price: "¥988",
      image: "/img/微信图片_20251218140953_193_1433.jpg"
    }
  ],

  // 预约服务
  bookingServices: [
    {
      id: "1",
      title: "通用证件快照",
      description: "拍摄尽早预约，提出拍摄要求",
      price: 40,
      duration: 30,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140955_194_1433.jpg"
    },
    {
      id: "2",
      title: "公司活动跟拍",
      description: "专业团队跟拍服务",
      price: 1800,
      duration: 240,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140957_196_1433.jpg"
    },
    {
      id: "3",
      title: "主题婚纱摄影",
      description: "多套主题婚纱拍摄",
      price: 3988,
      duration: 360,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218141003_197_1433.jpg"
    },
    {
      id: "4",
      title: "单套主题精修9张写真",
      description: "妆造服装一体化服务",
      price: 399,
      duration: 120,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218141009_200_1433.jpg"
    },
    {
      id: "5",
      title: "写真摄影",
      description: "个性化写真拍摄",
      price: 688,
      duration: 120,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218141011_201_1433.jpg"
    },
    {
      id: "6",
      title: "唯美写真",
      description: "唯美主题写真拍摄",
      price: 1388,
      duration: 180,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140939_183_1433.jpg"
    },
    {
      id: "7",
      title: "公司职业形象照",
      description: "专业职业形象照拍摄",
      price: 300,
      duration: 60,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140940_184_1433.jpg"
    },
    {
      id: "8",
      title: "单张形象照",
      description: "精修提供服装（不带妆造）",
      price: 198,
      duration: 45,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140941_185_1433.jpg"
    },
    {
      id: "9",
      title: "身份证照",
      description: "标准身份证照片拍摄",
      price: 90,
      duration: 20,
      validTime: "全时段可用",
      image: "/img/微信图片_20251218140942_186_1433.jpg"
    }
  ],

  // 商家信息
  merchantInfo: {
    about: "蔓莎公主摄影专注于婚纱摄影、写真摄影、儿童摄影、证件照、全家福摄影等专业摄影服务。我们拥有专业的摄影团队和先进的设备，致力于为每一位客户留下最美好的瞬间。新年结婚官宣照开拍，妆造服一体拍摄，1-2小时跟拍服务。",
    news: [
      {
        id: "1",
        title: "时光会走远，影像能长存",
        content: "一张全家福，是送给父母的最好礼物，是给孩子成长的温暖见证，也是兄弟姐妹之间情感的生动注脚。",
        time: "12月15日",
        image: "/img/微信图片_20251218140943_187_1433.jpg"
      },
      {
        id: "2", 
        title: "孕味时光，专属宠爱",
        content: "限时特惠！孕妇写真仅需788元，即可拥有两套精美造型，定格孕期最温柔的瞬间。专业团队用心捕捉每一寸光芒，让母爱在镜头前优雅绽放。",
        time: "12月15日",
        image: "/img/微信图片_20251218140944_188_1433.jpg"
      },
      {
        id: "3",
        title: "开年全家福特惠",
        content: "开年全家福两服2造，一家人内外景拍摄拍80张底片全送，仅需1288元",
        time: "12月15日", 
        image: "/img/微信图片_20251218140947_189_1433.jpg"
      },
      {
        id: "4",
        title: "开年婚纱特价",
        content: "开年婚纱特价2988内外景3套主题婚纱摄影",
        time: "12月15日", 
        image: "/img/微信图片_20251218140949_190_1433.jpg"
      },
      {
        id: "5",
        title: "纯净的油画公主风主题摄影",
        content: "纯净的油画公主风主题摄影",
        time: "12月15日", 
        image: "/img/微信图片_20251218140952_192_1433.jpg"
      },
      {
        id: "6",
        title: "秋冬主题摄影",
        content: "秋冬主题摄影",
        time: "12月15日", 
        image: "/img/微信图片_20251218140953_193_1433.jpg"
      },
      {
        id: "7",
        title: "公司形象照拍摄修图设计",
        content: "公司形象照拍摄修图，设计，证件照、形象照",
        time: "12月15日", 
        image: "/img/微信图片_20251218140955_194_1433.jpg"
      }
    ]
  },

  // 用户订单
  userOrders: [
    {
      id: "ORD001",
      serviceName: "通用证件快照",
      amount: 40,
      status: "已完成",
      createTime: "2024-12-15 14:30",
      image: "/img/微信图片_20251218140955_194_1433.jpg"
    },
    {
      id: "ORD002",
      serviceName: "主题婚纱摄影", 
      amount: 3988,
      status: "进行中",
      createTime: "2024-12-18 10:00",
      image: "/img/微信图片_20251218141003_197_1433.jpg"
    },
    {
      id: "ORD003",
      serviceName: "唯美写真", 
      amount: 1388,
      status: "已付款",
      createTime: "2024-12-17 16:20",
      image: "/img/微信图片_20251218140939_183_1433.jpg"
    }
  ],

  // 用户预约
  userAppointments: [
    {
      id: "APT001",
      serviceName: "身份证照",
      appointmentTime: "2024-12-20 14:00",
      status: "已确认",
      customerName: "张小姐",
      customerPhone: "138****8888"
    },
    {
      id: "APT002",
      serviceName: "公司职业形象照",
      appointmentTime: "2024-12-22 10:00", 
      status: "待确认",
      customerName: "李先生",
      customerPhone: "139****9999"
    },
    {
      id: "APT003",
      serviceName: "唯美写真",
      appointmentTime: "2024-12-25 15:30", 
      status: "已确认",
      customerName: "王女士",
      customerPhone: "136****6666"
    }
  ],

  // 可预约时间段
  availableTimeSlots: [
    "09:00-10:00",
    "10:00-11:00", 
    "14:00-15:00",
    "15:00-16:00",
    "16:00-17:00",
    "19:00-20:00"
  ],

  // 可预约日期
  availableDates: [
    "2024-12-20",
    "2024-12-21",
    "2024-12-22", 
    "2024-12-23",
    "2024-12-24",
    "2024-12-25"
  ]
};

module.exports = mockData;