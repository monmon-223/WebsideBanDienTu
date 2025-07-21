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
      internalValue: this.modelValue // tránh trực tiếp dùng modelValue
    };
  },
  watch: {
    modelValue(newVal) {
      if (
        this.editorInstance &&
        newVal !== this.internalValue &&
        newVal !== this.editorInstance.getData()
      ) {
        this.internalValue = newVal;
        this.editorInstance.setData(newVal);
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

      // Thiết lập nội dung ban đầu
      editor.setData(this.internalValue || '');

      editor.model.document.on('change:data', () => {
        const newData = editor.getData();
        if (newData !== this.internalValue) {
          this.internalValue = newData;
          this.$emit('update:modelValue', newData);
        }
      });
    }).catch(err => {
      console.error('Lỗi khởi tạo CKEditor:', err);
    });
  },
  beforeUnmount() {
    if (this.editorInstance && typeof this.editorInstance.destroy === 'function') {
      // Kiểm tra có đang destroy lần đầu
      try {
        this.editorInstance.destroy()
          .then(() => {
            this.editorInstance = null;
          })
          .catch(err => {
            console.warn('CKEditor destroy failed:', err);
          });
      } catch (e) {
        console.warn('CKEditor destroy exception:', e);
      }
    }
  }

};
</script>
