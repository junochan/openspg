(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["123510cb"],{"0764f399":function(e,l,a){"use strict";a.d(l,"__esModule",{value:!0}),a.d(l,"default",{enumerable:!0,get:function(){return r;}});var i=a("777fffbe"),n=a("4a5e97b9"),t=a("82f158a8"),s=i._(a("bf67d03f")),d=a("a99b5a6f");a("c9111fc6");let o=d.styled.div`
  padding: 24px 40px 24px;
  height: 100%;
  display: flex;
  flex-direction: column;
`;var r=()=>(0,n.jsxs)(o,{children:[(0,n.jsx)(t.Title,{level:"page",title:s.default.get({id:"spg.KnowledgeModeling.KnowledgeExploration.KnowledgeExploration",dm:"\u77E5\u8BC6\u63A2\u67E5"})}),(0,n.jsx)(d.Outlet,{})]});},"82f158a8":function(e,l,a){"use strict";a.d(l,"__esModule",{value:!0}),a.d(l,"Title",{enumerable:!0,get:function(){return d;}});var i=a("4a5e97b9"),n=a("a99b5a6f");a("c9111fc6");var t=a("b53a8596");let s=n.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,d=({className:e,style:l,level:a="page",title:d,titleExtra:o,showBack:r=!1,goBackCb:f,children:c})=>{let u=(0,n.useNavigate)();return(0,i.jsxs)(s,{$level:a,className:e,style:l,children:[(0,i.jsxs)("div",{className:"flex-row mb16",children:[(0,i.jsxs)("div",{className:"header",children:[r&&(0,i.jsx)(n.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,t.isFunction)(f)?f():u(-1)}),d]}),(0,i.jsx)("div",{children:o})]}),(0,i.jsx)("div",{children:c})]});};}}]);