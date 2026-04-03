import{_ as X,u as Z,o as ee,c as v,a as e,b as a,w as o,d as x,e as w,t as d,F as R,r as L,f as te,v as ae,g as ne,h as A,i as B,j as M,k as E,l as p,m as se,n as c,p as r,q as N,s as F,x as oe,y as le,z as H,A as re,B as ie,C as ce,D as de,E as ue,G as ge,H as ve,I as pe,J as me,K as q}from"./index-vlBjhdaJ.js";const _e={class:"app-container"},ye={class:"navbar"},fe={class:"navbar-container"},he={class:"navbar-brand"},be={class:"navbar-actions"},Ce={class:"main"},ke={class:"sidebar"},xe={class:"sidebar-header"},we={class:"sidebar-stats"},Se={class:"stat-item"},Ae={class:"stat-item"},Be={class:"category-tree"},Ne={class:"content"},$e={class:"content-header"},De={class:"page-title"},Ie={class:"search-container"},Te={class:"search-box"},Ve={class:"articles-container"},Re={key:0,class:"empty-state"},Le={class:"empty-description"},Me={key:1,class:"article-grid"},Ee={class:"article-card-header"},Fe={class:"article-category-badge"},He={class:"article-card-body"},qe={class:"article-title"},ze={class:"article-summary"},Ue={class:"article-card-footer"},je={class:"article-meta"},Je={class:"meta-item"},Ke={class:"meta-item"},Pe={key:0,class:"article-actions"},Qe=["onClick"],Oe={key:0,class:"pagination-container"},Ge={class:"pagination"},Ye=["disabled"],We={class:"page-info"},Xe=["disabled"],Ze={class:"footer"},et={class:"footer-container"},tt={class:"footer-text"},at={__name:"Home",setup(nt){const z=se(),C=Z(),m=p([]),g=p([]),_=p(""),u=p(null),y=p(1),$=p(10),k=p(1),S=p(0),f=p(new Set),h=E(()=>C.isLoggedIn),U=E(()=>C.isAdmin),j=s=>{f.value.has(s)?f.value.delete(s):f.value.add(s)},J=s=>{u.value=s,_.value="",b()},K={name:"CategoryItem",props:{category:{type:Object,required:!0},level:{type:Number,default:0},expandedCategories:{type:Object,required:!0},currentCategory:{type:[String,Number,null],default:null}},emits:["toggle","select"],template:`
    <div class="category-node">
      <div 
        class="category-header"
        :class="{ 'active': category.id == currentCategory }"
      >
        <span 
          v-if="category.children && category.children.length > 0" 
          class="category-toggle"
          :class="{ 'rotated': expandedCategories.has(category.id) }"
          @click="$emit('toggle', category.id)"
        >
          <el-icon><ArrowDown /></el-icon>
        </span>
        <span v-else class="category-toggle-placeholder"></span>
        <span 
          class="category-name"
          @click="$emit('select', category.id)"
        >
          {{ category.name }}
        </span>
      </div>
      <div 
        v-if="category.children && category.children.length > 0 && expandedCategories.has(category.id)" 
        class="subcategory-tree"
      >
        <CategoryItem
          v-for="subcategory in category.children"
          :key="subcategory.id"
          :category="subcategory"
          :level="level + 1"
          :expanded-categories="expandedCategories"
          :current-category="currentCategory"
          @toggle="$emit('toggle', $event)"
          @select="$emit('select', $event)"
        />
      </div>
    </div>
  `},P=s=>{const t=n=>{for(const i of n){if(i.id==s)return i.name;if(i.children){const l=t(i.children);if(l)return l}}return"未知分类"};return t(m.value)},D=()=>{y.value=1,b()},Q=()=>{_.value="",b()},I=s=>{y.value=s,b()},O=async s=>{await me.confirm("确定要删除这篇文章吗？","提示",{confirmButtonText:"确定",cancelButtonText:"取消",type:"warning"}).then(async()=>{try{await B.delete(`/api/articles/${s}`),b(),q.success("删除文章成功")}catch(t){console.error("删除文章失败:",t),q.error("删除文章失败，请稍后重试")}}).catch(()=>{})},G=()=>{C.logout(),z.push("/login")},Y=async()=>{try{const s=await B.get("/api/categories/root");m.value=s.data,m.value.length>0&&f.value.add(m.value[0].id)}catch(s){console.error("获取分类列表失败:",s),m.value=[{id:1,name:"技术文档",children:[{id:2,name:"前端开发"},{id:3,name:"后端开发"},{id:4,name:"移动开发"}]},{id:5,name:"产品管理",children:[{id:6,name:"需求分析"},{id:7,name:"用户体验"}]},{id:8,name:"公司制度"}],f.value.add(1)}},b=async()=>{try{let s="/api/articles";u.value&&(s=`/api/articles/category/${u.value}`),_.value&&(s=`/api/articles/search?keyword=${encodeURIComponent(_.value)}`),console.log("加载文章，URL:",s),console.log("当前分类:",u.value),console.log("搜索关键词:",_.value);const t=await B.get(s);console.log("后端返回的文章数据:",t.data),g.value=t.data.map(n=>{const i=n.content?n.content.substring(0,100)+"...":"";return{...n,summary:i}}),console.log("处理后的文章数据:",g.value),S.value=g.value.length,k.value=Math.ceil(S.value/$.value)}catch(s){console.error("获取文章列表失败:",s);let t=[{id:1,title:"Vue 3 入门教程",content:`# Vue 3 入门教程

## 什么是 Vue 3

Vue 3 是一款流行的前端框架，用于构建用户界面。

## 核心特性

- Composition API
- Teleport
- Fragments
- 更好的 TypeScript 支持

## 安装

\`\`\`bash
npm create vite@latest my-vue-app -- --template vue
cd my-vue-app
npm install
npm run dev
\`\`\`
`,category:{id:2,name:"前端开发"},createTime:new Date("2024-01-01"),author:{username:"admin"}},{id:2,title:"Spring Boot 实战",content:`# Spring Boot 实战

## 什么是 Spring Boot

Spring Boot 是 Java 后端开发的主流框架，用于快速构建生产级别的应用。

## 核心特性

- 自动配置
- 嵌入式服务器
- 生产就绪特性
- 开箱即用的依赖管理

## 安装

使用 Spring Initializr 创建项目：

1. 访问 https://start.spring.io/
2. 选择项目类型、语言、版本
3. 添加依赖
4. 生成项目并下载

\`\`\`bash
# 运行项目
./mvnw spring-boot:run
\`\`\`
`,category:{id:3,name:"后端开发"},createTime:new Date("2024-01-02"),author:{username:"admin"}},{id:3,title:"React Native 开发指南",content:`# React Native 开发指南

## 什么是 React Native

React Native 是 Facebook 开发的跨平台移动应用开发框架，使用 JavaScript 和 React 构建原生移动应用。

## 核心特性

- 跨平台开发
- 原生性能
- 热重载
- 丰富的组件库

## 安装

\`\`\`bash
# 安装 Expo CLI
npm install -g expo-cli

# 创建项目
expo init my-app
cd my-app

# 运行项目
expo start
\`\`\`
`,category:{id:4,name:"移动开发"},createTime:new Date("2024-01-03"),author:{username:"admin"}}];u.value&&(t=t.filter(n=>n.category.id==u.value)),g.value=t.map(n=>{const i=n.content.substring(0,100)+"...";return{...n,summary:i}}),console.log("使用模拟数据，筛选后的文章:",g.value),S.value=g.value.length,k.value=Math.ceil(S.value/$.value)}},W=s=>s?new Date(s).toLocaleDateString("zh-CN"):"";return ee(()=>{console.log("Home页面加载，用户登录状态:",C.isLoggedIn),console.log("Home页面加载，用户管理员状态:",C.isAdmin),Y(),b()}),(s,t)=>{const n=M("el-icon"),i=M("router-link");return c(),v("div",_e,[e("header",ye,[e("div",fe,[e("div",he,[a(i,{to:"/",class:"brand-link"},{default:o(()=>[a(n,{class:"brand-icon"},{default:o(()=>[a(r(N))]),_:1}),t[3]||(t[3]=e("span",{class:"brand-name"},"Q&A信息平台",-1))]),_:1})]),e("div",be,[h.value?(c(),x(i,{key:0,to:{path:"/new",query:u.value?{categoryId:u.value}:{}},class:"btn btn-primary"},{default:o(()=>[a(n,{class:"btn-icon"},{default:o(()=>[a(r(F))]),_:1}),t[4]||(t[4]=e("span",null,"新建问题",-1))]),_:1},8,["to"])):w("",!0),h.value&&U.value?(c(),x(i,{key:1,to:"/admin",class:"btn btn-secondary"},{default:o(()=>[a(n,{class:"btn-icon"},{default:o(()=>[a(r(oe))]),_:1}),t[5]||(t[5]=e("span",null,"管理中心",-1))]),_:1})):w("",!0),h.value?(c(),v("button",{key:2,onClick:G,class:"btn btn-danger"},[a(n,{class:"btn-icon"},{default:o(()=>[a(r(le))]),_:1}),t[6]||(t[6]=e("span",null,"退出登录",-1))])):(c(),x(i,{key:3,to:"/login",class:"btn btn-primary"},{default:o(()=>[a(n,{class:"btn-icon"},{default:o(()=>[a(r(H))]),_:1}),t[7]||(t[7]=e("span",null,"登录",-1))]),_:1}))])])]),e("main",Ce,[e("aside",ke,[e("div",xe,[t[8]||(t[8]=e("h3",null,"分类导航",-1)),e("div",we,[e("div",Se,[a(n,null,{default:o(()=>[a(r(re))]),_:1}),e("span",null,d(m.value.length)+" 个分类",1)]),e("div",Ae,[a(n,null,{default:o(()=>[a(r(N))]),_:1}),e("span",null,d(g.value.length)+" 篇文章",1)])])]),e("div",Be,[(c(!0),v(R,null,L(m.value,l=>(c(),x(K,{key:l.id,category:l,level:0,"expanded-categories":f.value,"current-category":u.value,onToggle:j,onSelect:J},null,8,["category","expanded-categories","current-category"]))),128))])]),e("div",Ne,[e("div",$e,[e("h2",De,d(u.value?P(u.value):"全部文章"),1),e("div",Ie,[e("div",Te,[a(n,{class:"search-icon"},{default:o(()=>[a(r(ie))]),_:1}),te(e("input",{"onUpdate:modelValue":t[0]||(t[0]=l=>_.value=l),type:"text",placeholder:"搜索文章标题和内容...",class:"search-input",onKeyup:ne(D,["enter"])},null,544),[[ae,_.value]]),e("button",{onClick:Q,class:"reset-button"},[a(n,null,{default:o(()=>[a(r(ce))]),_:1})]),e("button",{onClick:D,class:"search-button"},[...t[9]||(t[9]=[e("span",null,"搜索",-1)])])])])]),e("div",Ve,[g.value.length===0?(c(),v("div",Re,[a(n,{class:"empty-icon"},{default:o(()=>[a(r(N))]),_:1}),t[11]||(t[11]=e("h3",{class:"empty-title"},"暂无文章",-1)),e("p",Le,d(u.value?"该分类下暂无文章":"系统中暂无文章")+d(h.value?"，快来创建第一篇文章吧！":"，请登录后查看更多内容。"),1),h.value?(c(),x(i,{key:0,to:"/new",class:"btn btn-primary empty-action"},{default:o(()=>[a(n,null,{default:o(()=>[a(r(F))]),_:1}),t[10]||(t[10]=e("span",null,"创建文章",-1))]),_:1})):w("",!0)])):(c(),v("div",Me,[(c(!0),v(R,null,L(g.value,l=>{var T,V;return c(),v("div",{key:l.id,class:"article-card"},[e("div",Ee,[e("span",Fe,d(((T=l.category)==null?void 0:T.name)||"未分类"),1)]),e("div",He,[e("h3",qe,[a(i,{to:"/article/"+l.id,class:"article-link"},{default:o(()=>[A(d(l.title),1)]),_:2},1032,["to"])]),e("p",ze,d(l.summary),1)]),e("div",Ue,[e("div",je,[e("div",Je,[a(n,null,{default:o(()=>[a(r(H))]),_:1}),e("span",null,d(((V=l.author)==null?void 0:V.username)||"未知"),1)]),e("div",Ke,[a(n,null,{default:o(()=>[a(r(de))]),_:1}),e("span",null,d(W(l.createTime)),1)])]),h.value?(c(),v("div",Pe,[a(i,{to:"/edit/"+l.id,class:"action-btn edit-btn"},{default:o(()=>[a(n,null,{default:o(()=>[a(r(ue))]),_:1})]),_:1},8,["to"]),e("button",{onClick:st=>O(l.id),class:"action-btn delete-btn"},[a(n,null,{default:o(()=>[a(r(ge))]),_:1})],8,Qe)])):w("",!0)])])}),128))]))]),k.value>1?(c(),v("div",Oe,[e("div",Ge,[e("button",{onClick:t[1]||(t[1]=l=>I(y.value-1)),disabled:y.value===1,class:"page-btn"},[a(n,null,{default:o(()=>[a(r(ve))]),_:1}),t[12]||(t[12]=e("span",null,"上一页",-1))],8,Ye),e("span",We,[t[13]||(t[13]=A(" 第 ",-1)),e("strong",null,d(y.value),1),t[14]||(t[14]=A(" 页，共 ",-1)),e("strong",null,d(k.value),1),t[15]||(t[15]=A(" 页 ",-1))]),e("button",{onClick:t[2]||(t[2]=l=>I(y.value+1)),disabled:y.value===k.value,class:"page-btn"},[t[16]||(t[16]=e("span",null,"下一页",-1)),a(n,null,{default:o(()=>[a(r(pe))]),_:1})],8,Xe)])])):w("",!0)])]),e("footer",Ze,[e("div",et,[e("p",tt,"© "+d(new Date().getFullYear())+" Q&A信息平台 - 简洁高效的知识管理系统",1)])])])}}},lt=X(at,[["__scopeId","data-v-32296338"]]);export{lt as default};
