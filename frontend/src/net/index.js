import axios from "axios";
import {ElMessage} from 'element-plus'

const authItemName = 'access_token'
const defaultFailure = (message, code, url) => {
    // console.warn(`URL: ${url}, state: ${code}, message: ${message})`)
    ElMessage.warning( message)
}
const defaultError = (err) => {
    console.error(err)
    ElMessage.warning('something went error!')
}
function takeAccessToken() {
    const TokenStr = localStorage.getItem(authItemName) || sessionStorage.getItem(authItemName);
    if (!TokenStr) return null;
    const authObj = JSON.parse(TokenStr);
    if (authObj.expire <= new Date().getTime()){
        //过期了,先删除,再新建一个
        deleteAccessToken();
        ElMessage.info('access token expired!')
        return null
    }
    return authObj.token
}
function accessHeader(){
    const token = takeAccessToken()
    return token ? {
        'Authorization': `Bearer ${token}`
    } : {}
}

export function unauthorized(){
    return !takeAccessToken()
}
function deleteAccessToken() {
    localStorage.removeItem(authItemName)
    sessionStorage.removeItem(authItemName);
}
function storeAccessToken(Token, remember, expire) {
    const authObj = {token: Token, expire: expire};
    const TokenStr = JSON.stringify(authObj);
    //勾选"记住我",就存储到本地和云端
    if (remember) {
        localStorage.setItem(authItemName, TokenStr)
    }
    sessionStorage.setItem(authItemName, TokenStr)

}
function internalPost(url, header, data, success, failure = defaultFailure, error) {
    axios.post(url, data, {headers: header}).then(({data}) => {
        if (data.code === 200) {
            ElMessage.info("please waiting...");
            console.log('Response data:', data);
            success(data.data);
        } else {
            console.log('Failure response:', data);
            ElMessage.warning(data.message);
            failure(data.message, data.code, url);
        }
    }).catch(err => {
        console.error('Network error:', err); // 打印完整错误信息
        ElMessage.warning('Network error: ' + err.message);
        if (error) error(err); // 调用错误回调
    })
}
function internalGet(url, header, success, failure, error) {
    axios.get(url, {headers: header}).then(({data}) => {
        if (data.code === 200) {
            ElMessage.info("please waiting...")
            success(data.data)
        } else {
            failure(data.message, data.code, url);
        }
    }).catch(err => {
        error && error(err)
        console.log(err)
    })
}
export function get(url, success, failure, error){
    internalGet(url, accessHeader(), success, failure = defaultFailure, error)
}
export function post(url, data, success, failure = defaultFailure){
    internalPost(url, accessHeader(), data, success, failure)
}
export function login(username, password, remember, success, failure = defaultFailure) {
    internalPost('/api/auth/login',
        {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        {
            username: username,
            password: password,
        },(data) => {
            storeAccessToken(data.token, remember, data.expire);
            ElMessage.success('login successfully')
            success(data)
        },failure)
}
export function logout(success, failure = defaultFailure) {
    get('/api/auth/logout', () =>{
        deleteAccessToken()
        ElMessage.success('logout successfully')
        success()
    }, failure)
}

export function register(form, success, failure = defaultFailure) {
    post('/api/auth/register',
        {...form},
        () => {
            success()
        },
        failure)
}


