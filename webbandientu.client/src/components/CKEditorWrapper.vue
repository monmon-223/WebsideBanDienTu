<script setup>
import { ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue';

const emit = defineEmits(['update:modelValue']);
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
});

const editorInstance = ref(null);
const editorElement = ref(null);
const isEditorReady = ref(false);
const data = ref(props.modelValue || '');

// Cập nhật khi prop thay đổi
watch(() => props.modelValue, (newVal) => {
  if (isEditorReady.value && editorInstance.value && newVal !== editorInstance.value.getData()) {
    editorInstance.value.setData(newVal);
  }
});

// Gửi dữ liệu khi người dùng nhập
watch(data, (val) => {
  emit('update:modelValue', val);
});

onMounted(async () => {
  if (!window.ClassicEditor) {
    console.error('❌ CKEditor CDN chưa được load.');
    return;
  }

  await nextTick();

  window.ClassicEditor.create(editorElement.value, {
    placeholder: 'Nhập nội dung đánh giá...',
    toolbar: ['heading', '|', 'bold', 'italic', 'link', 'bulletedList', 'numberedList', 'blockQuote'],
  })
    .then(editor => {
      editorInstance.value = editor;
      isEditorReady.value = true;

      editor.setData(props.modelValue || '');

      editor.model.document.on('change:data', () => {
        data.value = editor.getData();
      });
    })
    .catch(err => {
      console.error('Lỗi khởi tạo CKEditor:', err);
    });
});

onBeforeUnmount(() => {
  if (editorInstance.value) {
    editorInstance.value.destroy().catch(err => {
      console.error('Lỗi khi huỷ CKEditor:', err);
    });
  }
});
</script>

<template>
  <div ref="editorElement"></div>
</template>

<style scoped>
.ck-editor__editable_inline {
  min-height: 200px;
  border-radius: 8px;
  padding: 1rem;
  background-color: #fff;
  border: 1px solid #ccc;
}
</style>
