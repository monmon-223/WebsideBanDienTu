<script setup>
import { ref, watch, onMounted, onBeforeUnmount, defineEmits, defineProps } from 'vue';

const emit = defineEmits(['update:modelValue']);
const props = defineProps({
  modelValue: String
});

const editorInstance = ref(null);
const editorElement = ref(null);

const data = ref(props.modelValue || '');

watch(() => props.modelValue, (newVal) => {
  if (newVal !== data.value) {
    data.value = newVal;
    if (editorInstance.value) {
      editorInstance.value.setData(newVal);
    }
  }
});

watch(data, (val) => {
  emit('update:modelValue', val);
});

onMounted(() => {
  if (!window.ClassicEditor) {
    console.error('CKEditor CDN script chưa được load.');
    return;
  }
  window.ClassicEditor.create(editorElement.value, {
    placeholder: 'Nhập nội dung đánh giá...'
  }).then(editor => {
    editorInstance.value = editor;
    editor.model.document.on('change:data', () => {
      data.value = editor.getData();
    });
  }).catch(err => {
    console.error('Lỗi khởi tạo CKEditor:', err);
  });
});

onBeforeUnmount(() => {
  if (editorInstance.value) {
    editorInstance.value.destroy();
  }
});
</script>

<template>
  <div ref="editorElement"></div>
</template>
