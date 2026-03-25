<template>
  <div >
    <div style="display: flex;align-content: center;grid-gap: 10px;margin-bottom: 20px">
      <div class="card" style="display: flex;align-content: center;flex: 1;grid-gap: 20px;padding: 20px">
        <img src="@/assets/imgs/志愿活动.png" alt="" style="width: 80px;height: 80px">
        <div style="font-size:20px;flex: 1">
            <div style="font-size: 20px;padding-top: 10px" >志愿活动</div>
             <div style="font-size: 20px;font-weight: bold;padding-top: 10px">{{data.count.activityCount||0}}</div>
        </div>
      </div>
      <div class="card" style="display: flex;align-content: center;flex: 1;grid-gap: 20px;padding: 20px">
        <img src="@/assets/imgs/帖子.png" alt="" style="width: 80px;">
        <div style="font-size:20px;flex: 1">
          <div style="font-size: 20px;padding-top: 10px" >社区帖子</div>
          <div style="font-size: 20px;font-weight: bold;padding-top: 10px">{{data.count.postsCount||0}}</div>
        </div>
      </div>
      <div class="card" style="display: flex;align-content: center;flex: 1;grid-gap: 20px;padding: 20px">
        <img src="@/assets/imgs/兑换订单.png" alt="" style="width: 80px;">
        <div style="font-size:20px;flex: 1">
          <div style="font-size: 20px;padding-top: 10px" >兑换订单</div>
          <div style="font-size: 20px;font-weight: bold;padding-top: 10px">{{data.count.ordersCount||0}}</div>
        </div>
      </div>
      <div class="card" style="display: flex;align-content: center;flex: 1;grid-gap: 20px;padding: 20px">
        <img src="@/assets/imgs/志愿者.png" alt="" style="width: 80px;">
        <div style="font-size:20px;flex: 1">
          <div style="font-size: 20px;padding-top: 10px" >志愿者</div>
          <div style="font-size: 20px;font-weight: bold;padding-top: 10px">{{data.count.volunteerCount||0}}</div>
        </div>
      </div>
    </div>

    <div class="card" style="margin-bottom: 20px">
      <div style="height: 400px;"  ref="lineRef"></div>
    </div>

    <div style="display: flex;grid-gap: 10px;align-content: center;">
      <div class="card" style="flex:1">
        <div style="height: 400px;"  ref="pieRef"></div>
      </div>
      <div class="card" style="flex:1">
        <div style="height: 400px;"  ref="barRef"></div>
      </div>
    </div>


  </div>
</template>

<script  setup>
import {onMounted, reactive, ref} from "vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts';

  const data = reactive({
    count:{}
  })

const lineRef = ref(null)
const pieRef = ref(null)
const barRef = ref(null)

onMounted(()=>{
  getCount()
  initChart()
})

const LineOptions={
  title: {
    text: '近一周每日活动报名人数趋势图',
    subtext: '统计维度：每日活动报名人数',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis'
  },
  xAxis: {
    type: 'category',
    data: [],
    name: '日期',
  },
  yAxis: {
    type: 'value',
    name: '报名人数'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  series: [
    {
      data: [],
      type: 'line',
      smooth: true,
      markPoint: {
        data: [
          { type: 'max', name: '最大值' },
          { type: 'min', name: '最小值' }
        ]
      },
      markLine: {
        data: [
          { type: 'average', name: '平均值' }
        ]
      }
    }
  ]
}


const PieOption = {
  title: {
    text: '不同类型的活动数量分布图',
    subtext: '统计维度：不同类型的活动数量',
    left: 'center'
  },
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: 'Access From',
      type: 'pie',
      radius: '50%',
      data: [],
      label: {
        show: true,
        formatter: '{b}: {d}%'  // 显示名称和百分比
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
};


  const BarOption = {
    title: {
      text: '不同类型社区论坛帖子数量统计图',
      subtext: '统计维度：不同类型社区论坛帖子数量',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: [],
      name: '帖子类型',
    },
    yAxis: {
      type: 'value',
      name: '帖子数量'
    },
    series: [
      {
        data: [],
        type: 'bar',
        backgroundStyle: {
          color: 'rgba(180, 180, 180, 0.2)'
        },
        itemStyle:{
          color:function(params){
            const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc'];
            return colors[params.dataIndex % colors.length];
          }
        },
      }
    ]
  }

  const getCount =  () => {
    request.get("/count").then(res=>{
      data.count = res.data
    })
  }

  const initChart=()=>{
    setTimeout(()=>{
      if(lineRef.value){
        const myChart = echarts.init(lineRef.value);
        request.get("/line").then(res=>{
          LineOptions.xAxis.data = res.data.x
          LineOptions.series[0].data = res.data.y
          myChart.setOption(LineOptions);
          console.log('line返回数据：',res.data)
        })
      }

      if(pieRef.value){
        const myChart = echarts.init(pieRef.value);
        request.get("/pie").then(res=>{
          PieOption.series[0].data = res.data
          myChart.setOption(PieOption);
          console.log('pie返回数据：',res.data)
        })
      }

      if(barRef.value){
        const myChart = echarts.init(barRef.value);
        request.get("/bar").then(res=>{
          BarOption.xAxis.data = res.data.x
          BarOption.series[0].data = res.data.y
          myChart.setOption(BarOption);
          console.log('bar返回数据：',res.data)
        })
      }
    },100)
  }

</script>
<style scoped>

</style>
