<template>

<Sidebar></Sidebar>
<hearder></hearder>

</template>
<script>
import Sidebar from '../../layouts/Sidebar.vue';
import Quanlyheader from '../../layouts/Quanlyheader.vue';

export default {

  components:{
    Sidebar:Sidebar,
    hearder: Quanlyheader
  }}
  </script>
