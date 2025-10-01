const TIME_MS 1000
const TIME_S 1000000
const TIME_US 1

:time_us
PUSH TIME_US
jsr :time
rsr

:time_ms
PUSH TIME_MS
jsr :time
rsr

:time_s
PUSH TIME_S
jsr :time
rsr

:time
pop @Y
syscall 7 0 0
pop @X
div @X @Y
rsr

:sleep
pop @X
syscall 10 @X 0
rsr