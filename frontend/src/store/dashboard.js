import { defineStore } from 'pinia';
import { get } from '@/net/index.js';

export const useDashboardStore = defineStore('dashboard', {
  state: () => ({
    summary: {
      downloadCount: 0,
      mediaCount: 0,
      imageCount: 0,
      fileCount: 0,
      noteCount: 0
    },
    systemInfo: {
      storageUsed: 0,
      storageTotal: 100,
      memoryUsage: 0,
      cpuLoad: 0
    },
    loading: false
  }),

  actions: {
    fetchSummary() {
      this.loading = true;
      get('/api/dashboard/summary', (data) => {
        if (data) {
          this.summary = { ...this.summary, ...data };
          if (data.systemInfo) this.systemInfo = { ...this.systemInfo, ...data.systemInfo };
        }
        this.loading = false;
      }, () => {
        this.loading = false;
      });
    }
  }
});
