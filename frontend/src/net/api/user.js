import {get} from "@/net/index.js";
import {useStore} from "@/store/index.js";

export const getUserInfo = (loadingRef ) => {
    loadingRef.value = true
    const store = useStore()
    get('api/user/info', (data) => {
        loadingRef.value = false
        store.setUser?.(data)
    })
}