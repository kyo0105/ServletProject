# 🍕 도미노피자 웹 서비스 · Servlet/JSP Model2

> 도미노피자 웹사이트를 참고해 고객 · 주문 서비스를 **Servlet/JSP Model2** 방식으로 구현한 **5인 팀 프로젝트**입니다.

## 📋 프로젝트 정보

| 항⁠목 | 내용 |
| --- | --- |
| 기⁠간 | 2021.12.20 ~ 2022.01.17 (4주) |
| 인⁠원 | 5명 (고객 서비스 · 주문 서비스 파트로 분담) |
| 담⁠당 | 회원가입, 회원 · 관리자 로그인 · 로그아웃, 공지사항 |
| 화⁠면 | 도미노피자 사이트 HTML/CSS 활용, jQuery · Ajax 로직 구현 |

## 🛠 기술 스택

| 구⁠분 | 기술 |
| --- | --- |
| Backend | Java 8 · Servlet · JDBC · json-lib |
| View | JSP · JSTL · EL · JavaScript · jQuery · Ajax |
| DB · Server | Oracle 11g XE · Tomcat DBCP · Apache Tomcat 8.5 |
| Tools | Eclipse · SQL Developer · eXERD |

## 🧭 요청 처리 구조

```mermaid
flowchart TB
    B(["Browser<br/>*.do 요청 · Ajax"])
    P["&nbsp;commandHandler.properties&nbsp;<br/>URI = Handler 클래스"]

    subgraph PRE["Presentation"]
        direction LR
        DS["<b>DispatcherServlet</b><br/>URI로 Handler 조회"]
        H["<b>Handler</b><br/>파라미터 처리<br/>View 이름 또는 null 반환"]
        V["<b>JSP</b><br/>화면 렌더링"]
        DS --> H
        H -- "forward<br/>/pages/이름.jsp" --> V
    end
    subgraph BIZ["Business"]
        S["<b>Service</b><br/>Connection 획득<br/>트랜잭션 처리"]
    end
    subgraph DAT["Data Access"]
        D["<b>DAO</b><br/>SQL 실행<br/>ResultSet → DTO"]
    end
    CP[["Tomcat 커넥션 풀<br/>JNDI · context.xml"]]
    DB[("Oracle 11g")]

    B --> PRE
    P -. "init() 시 Handler 객체 생성" .-> PRE
    PRE --> BIZ --> DAT --> DB
    BIZ -. "getConnection()" .-> CP -.- DB

    classDef pre fill:#E8F1FB,stroke:#4A7FC1,color:#1B2B40
    classDef biz fill:#EAF6EC,stroke:#4E9A5B,color:#1B3320
    classDef dat fill:#FFF4E5,stroke:#D08A2E,color:#3D2A10
    classDef ext fill:#F4F4F4,stroke:#8A8A8A,color:#222
    class DS,H,V pre
    class S biz
    class D dat
    class B,P,CP,DB ext
    style PRE fill:#FAFBFD,stroke:#B8C7DA
    style BIZ fill:#FAFDFA,stroke:#BCD6C0
    style DAT fill:#FFFCF7,stroke:#E3CBA6
```

- `*.do` 요청은 DispatcherServlet이 받아, `commandHandler.properties`에 등록된 URI–Handler 매핑으로 Handler를 실행합니다.
- Handler가 View 이름을 반환하면 JSP로 forward하고, `null`을 반환하면 forward 없이 직접 응답합니다. (Ajax 요청은 화면 없이 결과 데이터만 응답)

## ✨ 주요 기능

- **회원가입**: 아이디 · 이메일 · 휴대전화 Ajax 중복 확인, 회원 정보와 수신 동의를 하나의 트랜잭션으로 저장
- **로그인**: 회원 · 관리자 공통 로그인, 세션에 구분 저장, 아이디 저장 쿠키(7일)
- **공지사항**: 제목 / 내용 / 제목+내용 검색, 검색 조건을 유지하는 페이징, 관리자 전용 등록 · 수정 · 삭제 (세션 확인)

## 🧯 트러블슈팅 · Ajax JSON 응답 오류

- **문제**: 아이디 중복 확인 버튼을 눌러도 결과가 표시되지 않음
- **원인**: Handler가 만든 JSON을 회원가입 JSP로 forward해 화면 HTML 전체가 응답됨 → 클라이언트에서 JSON 해석 실패
- **1차 해결**: JSON만 출력하는 전용 JSP를 만들어 기능 정상화
- **최종 해결**: 데이터만 필요한 요청이 JSP를 거치지 않도록, Handler에서 `application/json`으로 직접 응답하고 `null`을 반환해 forward 생략

코드: [IdCheckHandler.java](https://github.com/kyo0105/ServletProject/blob/main/src/main/java/domino/handler/IdCheckHandler.java)

## 📁 담당 코드

경로 기준: Java `src/main/java/domino/` · JSP `src/main/webapp/pages/` · JS `src/main/webapp/js/`

| 계⁠층 | 파일 |
| --- | --- |
| Handler | `LoginHandler` · `LogoutHandler` · `RegStepHandler` · `MemberInsertHandler` · `IdCheckHandler` · `EmailCheckHandler` · `PhoneAuthHandler`<br>`NoticeListHandler` · `NoticeViewHandler` · `NoticeWriteHandler` · `NoticeEditHandler` · `NoticeDeleteHandler` |
| Service | `LoginService` · `MemberInsertService` · `IdCheckService` · `EmailCheckService` · `PhoneAuthService`<br>`NoticeListService` · `NoticePagingService` · `NoticeViewService` · `NoticeWriteService` · `NoticeEditContService` · `NoticeEditService` · `NoticeDeleteService` |
| DAO | `MemberDAO` · `EmpDAO` · `NoticeDAO` (인터페이스 `IMember` · `IEmp` · `INotice`) |
| DTO | `MemberDTO` · `AgreeDTO` · `EmpDTO` · `NoticeDTO` · `PageBlock` |
| JSP | `global/login.jsp` · `member/regStep1.jsp` · `regStep2.jsp` · `regStep2Proc.jsp` · `phoneAuth.jsp`<br>`notice/newsList.jsp` · `newsView.jsp` · `newsWrite.jsp` · `newsEdit.jsp` |
| JS | `login.js` · `member.js` |
