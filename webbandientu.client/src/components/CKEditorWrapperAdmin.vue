<template>
  <div ref="editorElement"></div>
</template>

<script>
export default {
  name: 'CKEditorWrapperAdmin',
  props: {
    modelValue: {
      type: String,
      default: ''
    }
  },
  emits: ['update:modelValue'],
  data() {
    return {
      editorInstance: null,
      data: this.modelValue
    };
  },
  watch: {
    modelValue(newVal) {
      if (newVal !== this.data) {
        this.data = newVal;
        if (this.editorInstance) {
          this.editorInstance.setData(newVal);
        }
      }
    }
  },
  mounted() {
    if (!window.ClassicEditor) {
      console.error('CKEditor CDN chưa được load.');
      return;
    }

    window.ClassicEditor.create(this.$refs.editorElement, {
      placeholder: 'Nhập nội dung đánh giá...'
    }).then(editor => {
      this.editorInstance = editor;
      editor.model.document.on('change:data', () => {
        this.data = editor.getData();
        this.$emit('update:modelValue', this.data);
      });
    }).catch(err => {
      console.error('Lỗi khởi tạo CKEditor:', err);
    });
  },
  beforeUnmount() {
    if (this.editorInstance) {
      this.editorInstance.destroy();
    }
  }
};
</script>
