import { ref, type Ref } from 'vue'
import { getDictDataByType } from '@/api/system/dict'
import type { SysDictData } from '@/api/system/dict'

/** 字典缓存：同一 dictType 只请求一次，页面切换后复用 */
const dictCache = new Map<string, SysDictData[]>()

/**
 * 字典数据组合式函数
 * @param dictType 字典类型标识（如 sys_user_sex）
 * @returns 响应式字典数据列表
 */
export function useDict(dictType: string): Ref<SysDictData[]> {
  const dictData = ref<SysDictData[]>([])

  if (dictCache.has(dictType)) {
    dictData.value = dictCache.get(dictType)!
  } else {
    getDictDataByType(dictType)
      .then(res => {
        const list = res.data || []
        dictCache.set(dictType, list)
        dictData.value = list
      })
      .catch(() => {
        dictData.value = []
      })
  }

  return dictData
}

/** 按 value 查字典标签（用于表格列、el-tag 文本） */
export function useDictLabel(dictType: string): (value: string | number) => string {
  const dictData = useDict(dictType)
  return (value: string | number) => {
    const item = dictData.value.find(d => d.dictValue === String(value))
    return item?.dictLabel || String(value)
  }
}

/** 按 value 查字典标签 + el-tag 样式（用于 el-tag 列） */
export function useDictTag(dictType: string): (value: string | number) => { label: string; type: string } {
  const dictData = useDict(dictType)
  return (value: string | number) => {
    const item = dictData.value.find(d => d.dictValue === String(value))
    return {
      label: item?.dictLabel || String(value),
      type: item?.listClass || 'info',
    }
  }
}

/** 清除指定类型的字典缓存（字典数据修改后调用） */
export function clearDictCache(dictType?: string) {
  if (dictType) {
    dictCache.delete(dictType)
  } else {
    dictCache.clear()
  }
}
