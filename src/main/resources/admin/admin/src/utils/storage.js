const storage = {
    set(key, value) {
        localStorage.setItem(key, JSON.stringify(value));
    },
    get(key) {
        const value = localStorage.getItem(key);
        if (!value) return null;
        
        try {
            // 尝试JSON解析
            const parsed = JSON.parse(value);
            // 如果解析成功且是字符串，返回字符串值
            if (typeof parsed === 'string') {
                return parsed;
            }
            // 如果是其他类型（对象、数组等），返回null（应该用getObj）
            return null;
        } catch (e) {
            // 如果解析失败，说明是普通字符串，直接返回
            return value;
        }
    },
    getObj(key) {
        return localStorage.getItem(key)?JSON.parse(localStorage.getItem(key)):null;
    },
    remove(key) {
        localStorage.removeItem(key);
    }
}
export default storage;